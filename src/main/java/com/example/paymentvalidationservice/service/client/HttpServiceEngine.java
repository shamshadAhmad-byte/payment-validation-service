package com.example.paymentvalidationservice.service.client;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.example.paymentvalidationservice.constant.ErrorCodeEnum;
import com.example.paymentvalidationservice.dto.HttpRequest;
import com.example.paymentvalidationservice.exception.ValidationException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class HttpServiceEngine {

    private final RestClient restClient;

    public ResponseEntity<String> makeHttpCall(HttpRequest request) {
        try {
            ResponseEntity<String> response = restClient.method(request.getMethod())
                    .uri(request.getUri())
                    .headers(headers -> headers.addAll(request.getHeaders()))
                    .body(request.getBody())
                    .retrieve()
                    .toEntity(String.class);

            return response;
        } catch (Exception exception) {
            ErrorCodeEnum error = ErrorCodeEnum.INTERNAL_SERVER_ERROR;

            log.info(
                    "HTTP call failed unexpectedly: method={}, uri={}, errorType={}, errorMessage={}",
                    request.getMethod(),
                    request.getUri(),
                    exception.getClass().getName(),
                    exception.getMessage(),
                    exception);

            throw new ValidationException(
                    error.getErrorCode(),
                    error.getErrorMessage(),
                    500);
        }
    }
    
}
