package com.aks.cashback_rewards;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Runs the whole application, with its real configuration, against in-memory H2. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CashbackRewardsApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void summaryAddsUpPurchasesForOneCard() throws Exception {
		record("card-1", "GROCERIES", "100.00"); // 3% = 3.00
		record("card-1", "TRAVEL", "200.00"); // 5% = 10.00
		record("card-1", "OTHER", "50.00"); // default 1% = 0.50
		record("card-2", "DINING", "999.00");

		mockMvc.perform(get("/api/v1/cards/card-1/cashback"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.purchaseCount").value(3))
				.andExpect(jsonPath("$.totalSpent").value(350.00))
				.andExpect(jsonPath("$.totalCashback").value(13.50));
	}

	@Test
	void cardWithoutPurchasesHasZeroTotals() throws Exception {
		mockMvc.perform(get("/api/v1/cards/unused/cashback"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.purchaseCount").value(0))
				.andExpect(jsonPath("$.totalCashback").value(0));
	}

	private void record(String cardId, String category, String amount) throws Exception {
		mockMvc.perform(post("/api/v1/purchases").contentType(MediaType.APPLICATION_JSON).content("""
				{"cardId": "%s", "merchant": "Some Shop", "category": "%s",
				 "amount": %s, "purchaseDate": "2025-01-15"}
				""".formatted(cardId, category, amount)))
				.andExpect(status().isCreated());
	}

}
