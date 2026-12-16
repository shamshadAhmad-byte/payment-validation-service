package com.example.paymentvalidationservice.service.client;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.example.paymentvalidationservice.dto.HttpRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HttpServiceEngine {

    private final RestClient restClient;

    public ResponseEntity<String> makeHttpCall(HttpRequest request) {
        ResponseEntity<String> response=restClient.method(request.getMethod())
                .uri(request.getUri())
                .headers(headers -> headers.addAll(request.getHeaders()))
                .body(request.getBody())
                .retrieve()
                .toEntity(String.class);

                return response;
    }
    
}
