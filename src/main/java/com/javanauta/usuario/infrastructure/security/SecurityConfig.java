
package com.javanauta.usuario.infrastructure.security;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// Classe responsável por centralizar as configurações de segurança da aplicação.
@Configuration

// Ativa a configuração personalizada do Spring Security.
@EnableWebSecurity

// Configura o esquema de autenticação JWT utilizado pela documentação Swagger.
@SecurityScheme(
        name = SecurityConfig.SECURITY_SCHEME,
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        scheme = "bearer"
)
public class SecurityConfig {

    // Nome do esquema de autenticação utilizado pelo Swagger.
    public static final String SECURITY_SCHEME = "bearerAuth";

    // Utilizado para gerar e validar os tokens JWT.
    private final JwtUtil jwtUtil;

    // Responsável por buscar os dados do usuário durante a autenticação.
    private final UserDetailsService userDetailsService;

    // Construtor utilizado para receber as dependências necessárias da configuração.
    @Autowired
    public SecurityConfig(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    // Registra o filtro de segurança que define as regras de acesso da aplicação.
    // Configura endpoints públicos, endpoints protegidos e autenticação JWT.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {

        try {

            // Cria o filtro responsável por extrair e validar o JWT das requisições.
            JwtRequestFilter jwtRequestFilter = new JwtRequestFilter(jwtUtil, userDetailsService);

            http
                    // Desativa a proteção CSRF, considerando que a API utiliza autenticação por token.
                    .csrf(AbstractHttpConfigurer::disable)

                    // Define quais endpoints podem ser acessados sem autenticação.
                    // Os demais endpoints precisam de um usuário autenticado.
                    .authorizeHttpRequests(authorize -> authorize

                            // Libera o acesso à documentação da API no Swagger.
                            .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                            // Permite cadastrar novos usuários sem precisar estar autenticado.
                            .requestMatchers(HttpMethod.POST, "/usuario").permitAll()

                            // Permite realizar login sem possuir um token JWT.
                            .requestMatchers(HttpMethod.POST, "/usuario/login").permitAll()

                            // Permite consultar endereços sem autenticação.
                            .requestMatchers(HttpMethod.GET, "/usuario/endereco/**").permitAll()

                            // Exige autenticação para os demais endpoints de /usuario/.
                            .requestMatchers("/usuario/**").authenticated()

                            // Exige autenticação para todas as outras requisições da aplicação.
                            .anyRequest().authenticated()
                    )

                    // Configura a aplicação para não armazenar autenticação em sessões HTTP.
                    .sessionManagement(session -> session

                            // Define a aplicação como stateless, utilizando o JWT em cada requisição.
                            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                    )

                    // Executa o filtro JWT antes do filtro padrão de autenticação por usuário e senha.
                    .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

            // Constrói e retorna a configuração de segurança.
            return http.build();

        } catch (Exception e) {
            throw new IllegalStateException("Falha ao configurar a cadeia de filtros de segurança", e);
        }
    }

    // Registra o componente responsável por codificar e verificar as senhas.
    @Bean
    public PasswordEncoder passwordEncoder() {

        // BCrypt transforma a senha em um hash antes de armazená-la no banco.
        return new BCryptPasswordEncoder();
    }

    // Registra o gerenciador responsável por coordenar o processo de autenticação.
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration){
            try {
                // Obtém o AuthenticationManager configurado pelo Spring Security.
                return authenticationConfiguration.getAuthenticationManager();

            } catch (Exception e) {
                throw new IllegalStateException("Falha ao configurar o AuthenticationManager", e);

            }
    }
}
