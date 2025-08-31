package com.example.Dropbox.Controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/dropbox/oauth")
public class DropboxOAuthController {

    @Value("${spring.security.oauth2.client.registration.dropbox.client-id}")
    private String clientId;

    @Value("${spring.security.oauth2.client.registration.dropbox.client-secret}")
    private String clientSecret;

    @Value("${spring.security.oauth2.client.registration.dropbox.redirect-uri}")
    private String redirectUri;

    private final WebClient webClient;
    private String accessToken;
    private String refreshToken;

    public DropboxOAuthController(WebClient.Builder builder) {
        this.webClient = builder.baseUrl("https://api.dropbox.com").build();
    }

    // Step 1: Redirect user to Dropbox login
    @GetMapping("/authorize")
    public void authorize(HttpServletResponse response) throws IOException {
        String url = "https://www.dropbox.com/oauth2/authorize" +
                "?client_id=" + clientId +
                "&response_type=code" +
                "&redirect_uri=" + redirectUri +
                "&token_access_type=offline";
        response.sendRedirect(url);
    }

    // Step 2: Callback from Dropbox
    @GetMapping("/callback")
    public Mono<ResponseEntity<Map<String, Object>>> callback(@RequestParam String code) {
        return webClient.post()
                .uri("/oauth2/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("code", code)
                        .with("grant_type", "authorization_code")
                        .with("client_id", clientId)
                        .with("client_secret", clientSecret)
                        .with("redirect_uri", redirectUri))
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .map(tokenResponse -> {
                    // Save tokens in memory
                    accessToken = (String) tokenResponse.get("access_token");
                    refreshToken = (String) tokenResponse.get("refresh_token");
                    return ResponseEntity.ok(tokenResponse);
                });
    }
}
