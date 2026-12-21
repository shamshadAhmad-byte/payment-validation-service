package com.example.paymentvalidationservice.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import lombok.Data;

@Data
@JsonPropertyOrder({ "mode", "successUrl", "lineItems" })
public class StripePaymentRequest {

	private String mode;

	private String successUrl;

	private List<LineItem> lineItems;

	@Data
	@JsonPropertyOrder({ "price", "quantity", "productName", "amount" })
	public static class LineItem {

		private String price;

		private Integer quantity;

		private String productName;

		private Integer amount;
	}
}
