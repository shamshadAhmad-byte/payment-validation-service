package com.example.paymentvalidationservice;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.security.GeneralSecurityException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import com.example.paymentvalidationservice.service.implementation.HmacSha256Service;
import com.example.paymentvalidationservice.constant.ErrorCodeEnum;

@SpringBootTest(properties = {
		"spring.security.user.name=test",
		"spring.security.user.password=test"
})
@AutoConfigureMockMvc
class PaymentValidationServiceApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	private String validSignature;

	private static final String AUTHORIZATION = "Basic dGVzdDp0ZXN0";

	@BeforeEach
	void setUp() throws GeneralSecurityException {
		validSignature = new HmacSha256Service().generateHmac("{}",
				ErrorCodeEnum.HMAC_SECRET);
	}

	@Test
	void getPaymentStatusReturnsRunning() throws Exception {
		mockMvc.perform(get("/payments").header(HttpHeaders.AUTHORIZATION, AUTHORIZATION))
				.andExpect(status().isOk())
				.andExpect(content().string("Payment service is running"));
	}

	@Test
	void createPaymentRejectsMissingRequiredFields() throws Exception {
		mockMvc.perform(post("/payments")
						.contentType("application/json")
						.header(HttpHeaders.AUTHORIZATION, AUTHORIZATION)
						.header(ErrorCodeEnum.PAYMENT_SIGNATURE_HEADER, validSignature)
						.content("{}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errorCode").value("10002"))
				.andExpect(jsonPath("$.errorMessage")
						.value("user: User details are required; payment: Payment details are required"));
	}

	@Test
	void createPaymentRejectsInvalidSignature() throws Exception {
		mockMvc.perform(post("/payments")
						.contentType("application/json")
						.header(HttpHeaders.AUTHORIZATION, AUTHORIZATION)
						.header(ErrorCodeEnum.PAYMENT_SIGNATURE_HEADER, "invalid")
						.content("{}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.errorCode").value(ErrorCodeEnum.INVALID_PAYMENT_SIGNATURE.getErrorCode()))
				.andExpect(jsonPath("$.errorMessage")
						.value(ErrorCodeEnum.INVALID_PAYMENT_SIGNATURE.getErrorMessage()));
	}

	@Test
	void createPaymentRequiresSignature() throws Exception {
		mockMvc.perform(post("/payments")
						.contentType("application/json")
						.header(HttpHeaders.AUTHORIZATION, AUTHORIZATION)
						.content("{}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errorCode").value(ErrorCodeEnum.MISSING_PAYMENT_SIGNATURE.getErrorCode()))
				.andExpect(jsonPath("$.errorMessage")
						.value(ErrorCodeEnum.MISSING_PAYMENT_SIGNATURE.getErrorMessage()));
	}

}
