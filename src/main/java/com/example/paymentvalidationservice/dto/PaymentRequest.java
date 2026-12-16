package com.example.paymentvalidationservice.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Data;

@Data
@JsonPropertyOrder({ "user", "payment" })
public class PaymentRequest {

	private User user;

	private Payment payment;

	@Data
	@JsonPropertyOrder({ "endUserId", "firstName", "lastName", "email", "phone", "country", "locale" })
	public static class User {

		private String endUserId;

		private String firstName;

		private String lastName;

		private String email;

		private String phone;

		private String country;

		private String locale;
	}

	@Data
	@JsonPropertyOrder({
			"totalAmount", "currency", "paymentType", "paymentMethod", "provider", "merchantTxnRef",
			"cancelUrl", "successUrl", "lineItems"
	})
	public static class Payment {

		private Integer totalAmount;

		private String currency;

		private String paymentType;

		private String paymentMethod;

		private String provider;

		private String merchantTxnRef;

		private String cancelUrl;

		private String successUrl;

		private List<LineItem> lineItems;
	}

	@Data
	@JsonPropertyOrder({ "quantity", "currency", "productName", "unitAmount" })
	public static class LineItem {


		private Integer quantity;

		private String currency;

		private String productName;

		private Integer unitAmount;
	}
}
