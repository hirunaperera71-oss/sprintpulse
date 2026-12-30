package io.sprintpulse.gateway.controller;

import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/fallback")
public class FallbackController {
    @GetMapping("/service")
    public Mono<Map<String, Object>> serviceFallback() {
        return Mono.just(Map.of(
                "status", "temporarily_unavailable",
                "message", "The requested SprintPulse service is temporarily unavailable. Please try again.",
                "timestamp", Instant.now().toString()));
    }
}
