package com.example.paymentvalidationservice.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import com.example.paymentvalidationservice.dto.validation.ValidPaymentTotal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonPropertyOrder({ "user", "payment" })
public class PaymentRequest {

	@Valid
	@NotNull(message = "User details are required")
	private User user;

	@Valid
	@NotNull(message = "Payment details are required")
	private Payment payment;

	@Data
	@JsonPropertyOrder({ "endUserId", "firstName", "lastName", "email", "phone", "country", "locale" })
	public static class User {

		@NotBlank(message = "End user ID is required")
		@Size(max = 255)
		private String endUserId;

		@NotBlank(message = "First name is required")
		@Size(max = 255)
		private String firstName;

		@NotBlank(message = "Last name is required")
		@Size(max = 255)
		private String lastName;

		@NotBlank(message = "Email address is required")
		@Email
		@Size(max = 320)
		private String email;

		@NotBlank(message = "Phone number is required")
		@Size(max = 50)
		private String phone;

		@NotBlank(message = "Country is required")
		@Size(max = 100)
		private String country;

		@NotBlank(message = "Locale is required")
		@Size(max = 50)
		private String locale;
	}

	@Data
	@JsonPropertyOrder({
			"totalAmount", "currency", "paymentType", "paymentMethod", "provider", "merchantTxnRef",
			"cancelUrl", "successUrl", "lineItems"
	})
	@ValidPaymentTotal
	public static class Payment {

		@NotNull(message = "Total amount is required")
		@Positive
		private Integer totalAmount;

		@NotBlank(message = "Currency is required")
		@Size(min = 3, max = 3)
		private String currency;

		@NotBlank(message = "Payment type is required")
		@Size(max = 100)
		private String paymentType;

		@NotBlank(message = "Payment method is required")
		@Size(max = 100)
		private String paymentMethod;

		@NotBlank(message = "Payment provider is required")
		@Size(max = 100)
		private String provider;

		@NotBlank(message = "Merchant transaction reference is required")
		@Size(max = 255)
		private String merchantTxnRef;

		@NotBlank(message = "Cancel URL is required")
		@Size(max = 2048)
		private String cancelUrl;

		@NotBlank(message = "Success URL is required")
		@Size(max = 2048)
		private String successUrl;

		@NotEmpty(message = "At least one line item is required")
		private List<@NotNull(message = "Line item must not be empty") @Valid LineItem> lineItems;
	}

	@Data
	@JsonPropertyOrder({ "quantity", "currency", "productName", "unitAmount" })
	public static class LineItem {

		@NotNull(message = "Line item quantity is required")
		@Positive
		private Integer quantity;

		@NotBlank(message = "Line item currency is required")
		@Size(min = 3, max = 3)
		private String currency;

		@NotBlank(message = "Product name is required")
		@Size(max = 255)
		private String productName;

		@NotNull(message = "Line item unit amount is required")
		@PositiveOrZero
		private Integer unitAmount;
	}
}
