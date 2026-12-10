package com.example.tasks.controller;

import java.util.Map;

import com.example.tasks.utils.ErrorResponse;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController 
@RequestMapping("/api/meow")
public class MeowController {

    private static final Logger log = LoggerFactory.getLogger(MeowController.class);

    @GetMapping
    public ResponseEntity<
    ?> meow() {
        try {
            ResponseCookie cookie = ResponseCookie.from("meow", "meow-meow")
                    .httpOnly(true)
                    .path("/")
                    .maxAge(3600)
                    .build();

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, cookie.toString())
                    .body(new ErrorResponse("OK", "Meow!")) ;
        } catch (IllegalArgumentException e) {
            log.error("Failed to set meow cookie", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse("INTERNAL_SERVER_ERROR", "Could not set cookie"));
        }
    }

    @GetMapping("/{id}")
    public Map<String, String> meowById(@PathVariable String id) {
        return Map.of("Meow! " , id);
    }

    @GetMapping("/newapi/{id}")
    public Map<String, Object> meowNewAPIById(@PathVariable String id) {
        return RestClient.create("https://jsonplaceholder.typicode.com")
                .get()
                .uri("/todos/{id}", id)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
    }
}
