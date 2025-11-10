package com.api_frete.gft.domain.services;

import com.api_frete.gft.domain.model.User;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class TokenService {

    @Value("auth.secret.key")
    private String secretKeyJWT;

    public String generateToken(User user){
        try {
            Algorithm algorithm = Algorithm.HMAC256(secretKeyJWT);
            String tokenJWT = JWT.create()
                    .withIssuer("auth-login")
                    .withSubject(user.getLogin())
                    .withExpiresAt(getExpirationDate())
                    .sign(algorithm);

            return tokenJWT;
        }catch(JWTCreationException ex){
            throw new RuntimeException("Erro ao gerar token JWT", ex);
        }
    }

    public String validateToken(String token){
        try {
            Algorithm algorithm = Algorithm.HMAC256(secretKeyJWT);
            return JWT.require(algorithm)
                    .withIssuer("auth-login")
                    .build()
                    .verify(token)
                    .getSubject();

        }catch(JWTVerificationException ex){
            throw new RuntimeException("Erro ao validar token", ex);
        }
    }

    public Instant getExpirationDate(){
        return LocalDateTime.now().plusHours(2).toInstant(ZoneOffset.of("-03:00"));
    }

}
