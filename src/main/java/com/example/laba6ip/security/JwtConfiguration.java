package com.example.laba6ip.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.*;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Clock;
import java.time.Duration;

@Configuration
@RequiredArgsConstructor
public class JwtConfiguration {

    private final JwtProperties properties;

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    KeyPair jwtSigningKey() throws NoSuchAlgorithmException {
        var generator = KeyPairGenerator.getInstance("RSA");

        generator.initialize(2048);

        return generator.generateKeyPair();
    }

    @Bean
    JwtEncoder jwtEncoder(KeyPair key) {
        return NimbusJwtEncoder.withKeyPair(
                (RSAPublicKey) key.getPublic(), (RSAPrivateKey) key.getPrivate()).build();
    }

    @Bean
    JwtDecoder jwtDecoder(KeyPair key, Clock clock) {
        var timestamps = new JwtTimestampValidator(Duration.ZERO);

        timestamps.setClock(clock);

        var decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) key.getPublic()).build();

        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                timestamps, new JwtIssuerValidator(properties.getIssuer())));

        return decoder;
    }
}
