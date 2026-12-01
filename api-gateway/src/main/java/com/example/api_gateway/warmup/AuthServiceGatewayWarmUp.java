package com.example.api_gateway.warmup;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.server.reactive.context.ReactiveWebServerApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.api_gateway.jwt.JwtService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

@Component
@Slf4j
@RequiredArgsConstructor
public class AuthServiceGatewayWarmUp {

    private static final String LOGIN_PATH = "/authservice/auth/login";
    private static final String FORGOT_PASSWORD_PATH = "/authservice/auth/forgot-password";
    private static final String USER_INFO_PATH = "/authservice/auth/api/user/userinfo";
    private static final String ADMIN_INFO_PATH = "/authservice/auth/api/admin/admininfo";
    
    private final ObjectMapper mapper;
    private final JwtService jwtService;
    
    private record WarmUpTarget(String path, Map<String, String> payload) {}

    private static final List<WarmUpTarget> TARGETS = List.of(
            new WarmUpTarget(LOGIN_PATH, Map.of("email", "warmup@gmail.com", "password", "warm")),
            new WarmUpTarget(FORGOT_PASSWORD_PATH, Map.of("email", "warmup@gmail.com")));
    
    private static final List<String> PROTECTED_PATH = List.of(USER_INFO_PATH, ADMIN_INFO_PATH); 
    
    @EventListener(ApplicationReadyEvent.class)
    public void authServiceWarmUp(ApplicationReadyEvent event) {
        int port = ((ReactiveWebServerApplicationContext) event.getApplicationContext()).getWebServer().getPort();
        WebClient client = WebClient.create("http://localhost:" + port);

        Flux.fromIterable(TARGETS)
            .flatMap(target -> {
                String body;
                try {
                    body = mapper.writeValueAsString(target.payload());
                } catch (Exception e) {
                    log.warn("Warm-up skipped for {}, could not build request body", target.path(), e);
                    return Flux.empty();
                }

                return Flux.range(1, 4)
                    .concatMap(i -> client.post()
                        .uri(target.path())
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(body)
                        .exchangeToMono(r -> r.releaseBody().thenReturn(r.statusCode()))
                        .timeout(Duration.ofSeconds(10))
                        .doOnNext(s -> log.info("Warm-up {}/4 {} -> {}", i, target.path(), s))
                        .onErrorResume(e -> {
                            log.warn("Warm-up {}/4 {} failed: {}", i, target.path(), e.getMessage());
                            return Mono.empty();
                        }));
            })
            .subscribe();
    }
    
    @EventListener(ApplicationReadyEvent.class)
    public void authServiceProtectedApiWarmUp(ApplicationReadyEvent event) {
    	 int port = ((ReactiveWebServerApplicationContext) event.getApplicationContext())
                 .getWebServer().getPort();
         WebClient client = WebClient.create("http://localhost:" + port);
         String token = jwtService.generateToken("warmup@gmail.com", "ROLE_WARM", 0, "Warm");
         
         Flux.fromIterable(PROTECTED_PATH)
         	.flatMap(path -> Flux.range(1, 4)
         		.concatMap(i -> client.get().uri(path)
         			.headers(h -> h.setBearerAuth(token))
         			.exchangeToMono(r -> r.releaseBody().thenReturn(r.statusCode()))
         			.doOnNext(s -> log.info("Warm-up {}/4 {} -> {}", i, path, s))
         			.onErrorResume(e -> {
         				log.warn("Warm-up {}/4 {} failed: {}", i, path, e.getMessage());
         				return Mono.empty();
         			})))
         	.subscribe();
    }
    
}