package com.example.api_gateway.warmup;

import java.time.Duration;
import java.util.List;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.server.reactive.context.ReactiveWebServerApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.example.api_gateway.jwt.JwtService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@Slf4j
@RequiredArgsConstructor
public class ProductServiceWarmUpGateway {
	
	private static final String FETCH_PRODUCT_BY_CATEGORY_PATH = "/product-service/api/products/warm";
	private static final String FETCH_PRODUCT_BY_ID_PATH = "/product-service/api/products/details/0";
	private static final String FETCH_PRODUCT_IMAGE_BY_ID_PATH = "/product-service/api/products/image/0";
	private static final String FETCH_ALL_PRODUCTS = "/product-service/api/products";
	
	private static final List<String> WARMUP_PATHS = List.of(FETCH_PRODUCT_BY_CATEGORY_PATH,
	        FETCH_PRODUCT_BY_ID_PATH, FETCH_PRODUCT_IMAGE_BY_ID_PATH, FETCH_ALL_PRODUCTS);
	
	private final JwtService jwtService;
	
	@EventListener(ApplicationReadyEvent.class)
	public void productServiceWarmUp(ApplicationReadyEvent event) {
	    int port = ((ReactiveWebServerApplicationContext) event.getApplicationContext())
	            .getWebServer().getPort();
	    WebClient client = WebClient.create("http://localhost:" + port);
	    String token = jwtService.generateToken("warmup@gmail.com", "ROLE_WARM", 0, "Warm");

	    Flux.fromIterable(WARMUP_PATHS)
	        .flatMap(path -> Flux.range(1, 4)
	            .concatMap(i -> client.get().uri(path)
	                .headers(h -> h.setBearerAuth(token))
	                .exchangeToMono(r -> r.releaseBody().thenReturn(r.statusCode()))
	                .timeout(Duration.ofSeconds(10))
	                .doOnNext(s -> log.info("Warm-up {}/4 {} -> {}", i, path, s))
	                .onErrorResume(e -> {
	                    log.warn("Warm-up {}/4 {} failed: {}", i, path, e.getMessage());
	                    return Mono.empty();
	                })))
	        .subscribe();
	}
}
