package com.example.paymentvalidationservice.service.helper;

import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

import com.example.paymentvalidationservice.dto.HttpRequest;
import com.example.paymentvalidationservice.dto.PaymentRequest;

@Component
public class PrepareHttpRequest {

    public HttpRequest prepareRequest(PaymentRequest paymentRequest) {
        

        HttpRequest request = new HttpRequest();
        request.setMethod(HttpMethod.POST);
        request.setBody(paymentRequest);
        return request;
    }

}
