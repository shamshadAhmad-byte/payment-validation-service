package com.example.paymentvalidationservice.service.helper;

import org.springframework.http.HttpMethod;

import com.example.paymentvalidationservice.dto.HttpRequest;

public class PrepareHttpRequest {

    public HttpRequest prepareRequest(String uri, Object body) {


        HttpRequest request = new HttpRequest();
        request.setMethod(HttpMethod.POST);
        request.setUri(uri);
        request.setBody(body);
        return request;
    }

}
