package com.example.paymentvalidationservice.service.helper;

import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;

import com.example.paymentvalidationservice.dto.HttpRequest;
import com.example.paymentvalidationservice.dto.PaymentRequest;
import com.example.paymentvalidationservice.dto.StripePaymentRequest;

@Component
public class PrepareHttpRequest {

    public HttpRequest prepareRequest(PaymentRequest paymentRequest) {
        HttpRequest request = new HttpRequest();
        request.setMethod(HttpMethod.POST);

        StripePaymentRequest stripeRequest = new StripePaymentRequest();
        stripeRequest.setMode("payment");
        stripeRequest.setSuccessUrl(paymentRequest.getPayment().getSuccessUrl());
        stripeRequest.setLineItems(paymentRequest.getPayment().getLineItems().stream()
                .map(lineItem -> {
                    StripePaymentRequest.LineItem stripeLineItem = new StripePaymentRequest.LineItem();
                    stripeLineItem.setQuantity(lineItem.getQuantity());
                    stripeLineItem.setProductName(lineItem.getProductName());
                    stripeLineItem.setAmount(lineItem.getUnitAmount());
                    return stripeLineItem;
                })
                .toList());
        request.setBody(stripeRequest);
        return request;
    }

}
