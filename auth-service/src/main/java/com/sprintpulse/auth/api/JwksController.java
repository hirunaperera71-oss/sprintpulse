package com.sprintpulse.auth.api;

import com.nimbusds.jose.jwk.JWKSet;
import com.sprintpulse.auth.config.SecurityConfig;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class JwksController {
    private final com.nimbusds.jose.jwk.RSAKey rsaKey;
    public JwksController(com.nimbusds.jose.jwk.RSAKey rsaKey) { this.rsaKey = rsaKey; }

    @GetMapping("/.well-known/jwks.json")
    public Object jwks() {
        return new JWKSet(rsaKey.toPublicJWK()).toJSONObject();
    }
}
