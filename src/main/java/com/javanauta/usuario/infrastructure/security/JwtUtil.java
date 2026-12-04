
package com.javanauta.usuario.infrastructure.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Date;

// Classe responsável por gerar, extrair informações e validar tokens JWT.
// O JWT permite identificar o usuário nas requisições após a autenticação.


@Service
public class JwtUtil {

    // Chave secreta utilizada para assinar e validar os tokens JWT.
    // Em produção, deve ser armazenada em uma variável de ambiente.
    private final String secretKey = "sua-chave-secreta-super-segura-que-deve-ser-bem-longa";

    // Gera um token JWT utilizando o nome de usuário e validade de uma hora.
    public String generateToken(String username) {
        return Jwts.builder()

                // Define o usuário como assunto (subject) do token.
                .setSubject(username)

                // Registra a data e o horário em que o token foi criado.
                .setIssuedAt(new Date())

                // Define a data de expiração do token para uma hora após sua emissão.
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60))

                // Converte a chave secreta em bytes e utiliza o algoritmo HS256
                // para gerar a assinatura digital do token.
                .signWith(Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8)),
                        SignatureAlgorithm.HS256)

                // Finaliza a construção e retorna o token JWT.
                .compact();
    }

    // Claims representam as informações armazenadas no corpo do token JWT.
    // Podem conter dados sobre o usuário e sobre o próprio token.

    // Extrai as informações do token e verifica sua assinatura.
    public Claims extractClaims(String token) {
        return Jwts.parser()

                // Define a chave secreta utilizada para verificar a assinatura do token.
                .setSigningKey(Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8)))

                // Constrói o parser responsável por analisar o JWT.
                .build()

                // Analisa o token e verifica sua estrutura, assinatura e validade temporal.
                .parseClaimsJws(token)

                // Retorna o corpo do token, onde estão armazenadas as claims.
                .getBody();
    }

    // Extrai o e-mail do usuário armazenado no campo subject (sub) do token.
    public String extrairEmailToken(String token) {

        // Obtém as claims e retorna o subject, que identifica o usuário.
        return extractClaims(token).getSubject();
    }

    // Verifica se o token JWT já ultrapassou sua data de expiração.
    public boolean isTokenExpired(String token) {

        // Compara a data de expiração do token com a data e horário atuais.
        // Retorna true se o token estiver expirado.
        return extractClaims(token).getExpiration().before(new Date());
    }

    // Valida se o token pertence ao usuário informado e ainda está válido.
    public boolean validateToken(String token, String username) {

        // Extrai o nome de usuário armazenado no token.
        final String extractedUsername = extrairEmailToken(token);

        // Compara o usuário do token com o usuário informado
        // e verifica se o token ainda não expirou.
        return (extractedUsername.equals(username) && !isTokenExpired(token));
    }
}
