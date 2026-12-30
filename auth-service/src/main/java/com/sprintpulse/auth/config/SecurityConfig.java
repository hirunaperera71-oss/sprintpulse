package com.sprintpulse.auth.config;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.util.FileCopyUtils;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
        .csrf(csrf -> csrf.disable())
        .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/v1/auth/register", "/api/v1/auth/login", "/.well-known/jwks.json", "/actuator/health", "/error").permitAll()
            .anyRequest().authenticated())
        .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    RSAKey rsaKey(@Value("${sprintpulse.jwt.private-key}") Resource privateResource,
                  @Value("${sprintpulse.jwt.public-key}") Resource publicResource) throws Exception {
        String privatePem = new String(FileCopyUtils.copyToByteArray(privateResource.getInputStream()), StandardCharsets.UTF_8);
        String publicPem = new String(FileCopyUtils.copyToByteArray(publicResource.getInputStream()), StandardCharsets.UTF_8);
        byte[] privateBytes = Base64.getMimeDecoder().decode(privatePem.replaceAll("-----[^-]+-----", ""));
        byte[] publicBytes = Base64.getMimeDecoder().decode(publicPem.replaceAll("-----[^-]+-----", ""));
        var factory = KeyFactory.getInstance("RSA");
        var privateKey = (RSAPrivateKey) factory.generatePrivate(new PKCS8EncodedKeySpec(privateBytes));
        var publicKey = (RSAPublicKey) factory.generatePublic(new X509EncodedKeySpec(publicBytes));
        return new RSAKey.Builder(publicKey).privateKey(privateKey).keyID(UUID.randomUUID().toString()).build();
    }

    @Bean
    JWKSource<SecurityContext> jwkSource(RSAKey rsaKey) {
        var set = new JWKSet(rsaKey);
        return (selector, context) -> selector.select(set);
    }

    @Bean
    JwtEncoder jwtEncoder(JWKSource<SecurityContext> source) {
        return new NimbusJwtEncoder(source);
    }
}
