package com.example.paymentvalidationservice.service.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.paymentvalidationservice.constant.ErrorCodeEnum;
import com.example.paymentvalidationservice.dto.HttpRequest;
import com.example.paymentvalidationservice.exception.ValidationException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class StripClient {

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

        ResponseEntity<String> response;
            response = httpServiceEngine.makeHttpCall(request);

        if (response.getStatusCode().is4xxClientError() || response.getStatusCode().is5xxServerError()) {
            log.warn("Strip Provider returned error status: {}", response.getStatusCode());
            HttpStatusCode status = response.getStatusCode();
            ErrorCodeEnum error = status.is4xxClientError()
                ? ErrorCodeEnum.STRIP_PROVIDER_CLIENT_ERROR
                : ErrorCodeEnum.STRIP_PROVIDER_SERVER_ERROR;
        throw new ValidationException(error.getErrorCode(), error.getErrorMessage(), status.value());
        }

        log.info("Response from Strip Provider: {}", response.getBody());
        return response;
    }

}
