package com.example.Dropbox.Controller;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/dropbox")
public class DropboxController {

    private final WebClient webClient;

    public DropboxController(WebClient.Builder builder) {
        this.webClient = builder.baseUrl("https://api.dropboxapi.com/2").build();
    }

    // Get Team Info
    @GetMapping("/team/info")
    public Mono<Map<String, Object>> getTeamInfo(@RequestHeader("Authorization") String token) {
        return webClient.post()
                .uri("/team/get_info")
                .header("Authorization", token)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<>() {});
    }

    // Get Plan/License Info
    @GetMapping("/team/plan")
    public Mono<Map<String, Object>> getPlanInfo(@RequestHeader("Authorization") String token) {
        return webClient.post()
                .uri("/team/features/get_values")
                .header("Authorization", token)
                .bodyValue("{\"features\": [\"team_selective_sync\"]}")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<>() {});
    }

    // List Users
    @GetMapping("/team/users")
    public Mono<Map<String, Object>> getUsers(@RequestHeader("Authorization") String token) {
        return webClient.post()
                .uri("/team/members/list_v2")
                .header("Authorization", token)
                .bodyValue("{}")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<>() {});
    }

    // Get Sign-in Events
    @GetMapping("/team/events")
    public Mono<Map<String, Object>> getEvents(@RequestHeader("Authorization") String token) {
        return webClient.post()
                .uri("/team_log/get_events")
                .header("Authorization", token)
                .bodyValue("{\"limit\": 10}")
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<>() {});
    }
}
