package com.fitness.gateway.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final WebClient userServiceWebClient;

    public Mono<Boolean> validateUser(String userId){
        log.info("Calling user validation api for user id : {}" , userId);
            return userServiceWebClient
                    .get()
                    .uri("api/users/{userId}/validate", userId)
                    .retrieve()
                    .bodyToMono(Boolean.class)
                    .onErrorResume(WebClientResponseException.class, e -> {
                        if(e.getStatusCode() == HttpStatus.NOT_FOUND){
                            throw new RuntimeException("User Not Found: " + userId);
                        } else if (e.getStatusCode() == HttpStatus.BAD_REQUEST) {
                            throw new RuntimeException("Invalid Request " + userId);
                        }
                        return Mono.error(new RuntimeException("Unexpected Error"));
                    });
    }

    public Mono<UserResponse> registerUser(RegisterRequest request) {

        log.info("Calling user Registration api for email : {}" , request.getEmail());
        return userServiceWebClient
                .post()
                .uri("api/users/register")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(UserResponse.class)
                .onErrorResume(WebClientResponseException.class, e -> {
                    if(e.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR){
                        throw new RuntimeException("Internal Server Error " + e.getMessage());
                    } else if (e.getStatusCode() == HttpStatus.BAD_REQUEST) {
                        throw new RuntimeException("Bad Request " + e.getMessage());
                    }
                    return Mono.error(new RuntimeException("Unexpected Error"));
                });
    }
}
