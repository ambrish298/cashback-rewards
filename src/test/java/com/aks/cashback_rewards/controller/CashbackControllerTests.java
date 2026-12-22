package com.aks.cashback_rewards.controller;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.aks.cashback_rewards.dto.PurchaseResponse;
import com.aks.cashback_rewards.exception.PurchaseNotFoundException;
import com.aks.cashback_rewards.model.PurchaseCategory;
import com.aks.cashback_rewards.service.CashbackService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CashbackController.class)
class CashbackControllerTests {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private CashbackService cashbackService;

	@Test
	void recordPurchaseReturnsCreated() throws Exception {
		when(cashbackService.recordPurchase(any())).thenReturn(
				new PurchaseResponse(7L, "card-1", "Some Shop", PurchaseCategory.GROCERIES, new BigDecimal("100.00"),
						LocalDate.of(2025, 1, 15), new BigDecimal("3.0"), new BigDecimal("3.00")));

		mockMvc.perform(post("/api/v1/purchases").contentType(MediaType.APPLICATION_JSON).content("""
				{"cardId": "card-1", "merchant": "Some Shop", "category": "GROCERIES",
				 "amount": 100.00, "purchaseDate": "2025-01-15"}
				"""))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", "/api/v1/purchases/7"))
				.andExpect(jsonPath("$.cashbackAmount").value(3.00));
	}

	@Test
	void invalidFieldsAreReported() throws Exception {
		mockMvc.perform(post("/api/v1/purchases").contentType(MediaType.APPLICATION_JSON).content("""
				{"cardId": " ", "merchant": "Some Shop", "category": "GROCERIES",
				 "amount": -5, "purchaseDate": "2999-01-01"}
				"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.cardId").exists())
				.andExpect(jsonPath("$.errors.amount").exists())
				.andExpect(jsonPath("$.errors.purchaseDate").exists());

		verifyNoInteractions(cashbackService);
	}

	@Test
	void unknownCategoryReturnsBadRequest() throws Exception {
		mockMvc.perform(post("/api/v1/purchases").contentType(MediaType.APPLICATION_JSON).content("""
				{"cardId": "card-1", "merchant": "Some Shop", "category": "NOPE",
				 "amount": 10, "purchaseDate": "2025-01-15"}
				"""))
				.andExpect(status().isBadRequest());
	}

	@Test
	void missingPurchaseReturnsNotFound() throws Exception {
		when(cashbackService.getPurchase(99L)).thenThrow(new PurchaseNotFoundException(99L));

		mockMvc.perform(get("/api/v1/purchases/99"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.detail").value("Purchase 99 not found"));
	}

}
