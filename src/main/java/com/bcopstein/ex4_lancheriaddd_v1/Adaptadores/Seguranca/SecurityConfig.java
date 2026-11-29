package com.bcopstein.ex4_lancheriaddd_v1.Adaptadores.Seguranca;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.ClientesRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Dados.UsuariosRepository;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Cliente;
import com.bcopstein.ex4_lancheriaddd_v1.Dominio.Entidades.Usuario;

@Configuration
public class SecurityConfig {
    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    // Regras de acesso de todos os endpoints
    @Bean
    public SecurityFilterChain filtros(HttpSecurity http, JwtService jwtService) throws Exception {
        http
            // API sem sessao e sem cookies (o login vai no token), entao CSRF nao se aplica
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(regras -> regras
                // Livres: boas-vindas, cadastro (UC11) e login (UC12)
                .requestMatchers(HttpMethod.GET, "/").permitAll()
                .requestMatchers(HttpMethod.POST, "/usuario/cadastro", "/usuario/login").permitAll()
                .requestMatchers("/error").permitAll()
                // UC1 a UC4: somente administrador
                .requestMatchers(HttpMethod.GET, "/cardapio/lista").hasRole("ADM")
                .requestMatchers(HttpMethod.PUT, "/cardapio/corrente/**").hasRole("ADM")
                .requestMatchers("/desconto/**").hasRole("ADM")
                // UC5 a UC10 e qualquer outra rota: precisa estar logado
                .anyRequest().authenticated())
            // Sem token valido: 401. Logado mas sem permissao: 403.
            .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .addFilterBefore(new JwtFiltro(jwtService), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Cria o administrador ao iniciar, usando as variaveis de ambiente ADMIN_EMAIL e ADMIN_SENHA.
    // Assim nenhuma senha de administrador fica escrita no codigo ou no data.sql.
    @Bean
    public CommandLineRunner criaAdministrador(UsuariosRepository usuariosRepository, PasswordEncoder passwordEncoder,
                                               @Value("${admin.email:}") String email,
                                               @Value("${admin.senha:}") String senha) {
        return args -> {
            if (email.isBlank() || senha.isBlank()) {
                log.warn("ADMIN_EMAIL/ADMIN_SENHA nao definidos: nenhum administrador criado");
                return;
            }
            String emailAdm = email.trim().toLowerCase();
            if (usuariosRepository.recuperaPorEmail(emailAdm) == null) {
                usuariosRepository.salva(new Usuario(emailAdm, passwordEncoder.encode(senha), Usuario.Papel.ADM, null));
            }
        };
    }

    // Da login aos clientes de exemplo do data.sql (9001 e 9002), todos com a senha da
    // variavel de ambiente CLIENTES_SENHA_TESTE. Sem a variavel, eles continuam sem login.
    @Bean
    public CommandLineRunner criaLoginClientesDeTeste(ClientesRepository clientesRepository,
                                                      UsuariosRepository usuariosRepository,
                                                      PasswordEncoder passwordEncoder,
                                                      @Value("${clientes.senha-teste:}") String senha) {
        return args -> {
            if (senha.isBlank()) {
                return;
            }
            for (Cliente cliente : clientesRepository.todos()) {
                String email = cliente.getEmail().trim().toLowerCase();
                if (usuariosRepository.recuperaPorEmail(email) == null) {
                    usuariosRepository.salva(new Usuario(email, passwordEncoder.encode(senha),
                                                         Usuario.Papel.CLIENTE, cliente.getCpf()));
                }
            }
        };
    }
}
