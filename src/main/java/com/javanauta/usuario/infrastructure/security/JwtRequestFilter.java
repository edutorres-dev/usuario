
package com.javanauta.usuario.infrastructure.security;

import com.javanauta.usuario.infrastructure.exception.dto.ErrorResponseDTO;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalDateTime;

// Filtro responsável por interceptar as requisições e validar o token JWT.
// Quando o token é válido, autentica o usuário no contexto do Spring Security.
public class JwtRequestFilter extends OncePerRequestFilter {

    // Utilizado para extrair informações do token e verificar sua validade.
    private final JwtUtil jwtUtil;

    // Responsável por buscar os dados do usuário no banco de dados.
    private final UserDetailsService userDetailsService;

    // Construtor utilizado pelo Spring para injetar as dependências do filtro.
    public JwtRequestFilter(JwtUtil jwtUtil, UserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        try {

            // Obtém o cabeçalho Authorization enviado pelo cliente.
            // Esse cabeçalho contém o token utilizado para autenticar o usuário.
            // Exemplo: Authorization: Bearer eyJhbGciOiJIUzI1Ni...
            final String authorizationHeader = request.getHeader("Authorization");

            // Verifica se o cabeçalho existe e começa com "Bearer ".
            // Bearer é o prefixo utilizado para indicar o envio de um token de autenticação.
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {

                // Remove o prefixo "Bearer " e extrai somente o token JWT.
                // substring(7) começa a leitura após os sete caracteres do prefixo.
                final String token = authorizationHeader.substring(7);

                // Extrai o e-mail armazenado no token JWT.
                final String username = jwtUtil.extrairEmailToken(token);

                // Verifica se o e-mail foi extraído e se ainda não existe uma autenticação registrada.
                // Isso evita realizar novamente a autenticação de um usuário já autenticado.
                if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                    // Busca os dados do usuário utilizando o e-mail extraído do token.
                    // O UserDetails contém informações e permissões necessárias para a autenticação.
                    UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                    // Verifica se o token é válido e corresponde ao usuário identificado.
                    if (jwtUtil.validateToken(token, username)) {

                        // Cria o objeto de autenticação com os dados e as permissões do usuário.
                        // userDetails → informações do usuário.
                        // null → a senha não é necessária nessa etapa.
                        // getAuthorities() → permissões associadas ao usuário.
                        UsernamePasswordAuthenticationToken authentication =
                                new UsernamePasswordAuthenticationToken(
                                        userDetails, null, userDetails.getAuthorities());

                        // Registra a autenticação no contexto de segurança do Spring.
                        // A partir desse momento, o Spring Security reconhece o usuário autenticado.
                        SecurityContextHolder.getContext().setAuthentication(authentication);
                    }
                }
            }

            // Permite que a requisição continue para os próximos filtros.
            // Após passar pela cadeia de filtros, ela poderá chegar ao Controller.
            chain.doFilter(request, response);

        } catch (ExpiredJwtException e) {

            // Define o status HTTP 401 para indicar que o token expirou.
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

            // Define que a resposta será enviada no formato JSON.
            response.setContentType("application/json");

            // Constrói e envia a resposta de erro com os detalhes da expiração do token.
            response.getWriter().write(buildError(
                    HttpStatus.UNAUTHORIZED.value(),
                    "Token expirado",
                    request.getRequestURI(),
                    e.getMessage()
            ));
        }
    }

    // Constrói a resposta de erro seguindo o padrão ErrorResponseDTO da aplicação.
    private String buildError(int status, String mensagem, String path, String error)
        throws ServletException {

        // Cria o objeto de resposta preenchendo os dados do erro.
        ErrorResponseDTO errorResponseDTO = ErrorResponseDTO.builder()
                .timestamp(LocalDateTime.now()) // Data e horário em que o erro ocorreu.
                .message(mensagem)              // Mensagem apresentada ao cliente.
                .error(error)                   // Descrição do erro ocorrido.
                .status(status)                 // Código HTTP correspondente ao erro.
                .path(path)                     // Caminho da requisição que gerou o erro.
                .build();

        // Utilizado para converter o objeto de resposta em JSON.
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            // Transforma o ErrorResponseDTO em uma String no formato JSON.
            return objectMapper.writeValueAsString(errorResponseDTO);

        } catch (JacksonException e) {

            // Lança uma exceção caso ocorra uma falha na conversão para JSON.
            throw new ServletException("Falha ao converter a resposta de erro para JSON.", e);
        }
    }
}
