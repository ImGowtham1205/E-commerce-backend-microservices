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
public class CommentServiceGatewayWarmUp {
	
	private static final String GET_COMMENT_COUNT_PATH = "/comment/api/user/commentcount/0";
	private static final String GET_COMMENTS_FOR_PRODUCT_PATH = "/comment/api/user/getcomments/0";
	private static final String GET_USER_ID_PATH = "/comment/api/user/getuserid";
	
	private static final List<String> WARMUP_PATHS = List.of(GET_COMMENT_COUNT_PATH, GET_COMMENTS_FOR_PRODUCT_PATH,
			GET_USER_ID_PATH);
	
	private final JwtService jwtService;
	
	@EventListener(ApplicationReadyEvent.class)
	public void commentServiceWarmUp(ApplicationReadyEvent event) {
		int port = ((ReactiveWebServerApplicationContext)event.getApplicationContext()).getWebServer().getPort();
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
