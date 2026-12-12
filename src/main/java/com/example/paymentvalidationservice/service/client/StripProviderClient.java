package com.example.paymentvalidationservice.service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.paymentvalidationservice.dto.HttpRequest;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class StripProviderClient {

    private final HttpServiceEngine httpServiceEngine;

    @Value("${strip.provider.url}")
    private String stripProviderUrl;

    public ResponseEntity<String> makeRequest(HttpRequest request) {
        HttpHeaders headers = new HttpHeaders();
        if (request.getHeaders() != null) {
            headers.addAll(request.getHeaders());
        }

        headers.set("Content-Type", "application/json");

        request.setUri(stripProviderUrl);
        request.setHeaders(headers);
        log.info("Request to Strip Provider: {}", request);

        ResponseEntity<String> response = httpServiceEngine.makeHttpCall(request);
        log.info("Response from Strip Provider: {}", response.getBody());
        return response;
    }

}
