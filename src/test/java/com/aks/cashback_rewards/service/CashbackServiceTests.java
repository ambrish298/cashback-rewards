package com.aks.cashback_rewards.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import com.aks.cashback_rewards.config.CashbackProperties;
import com.aks.cashback_rewards.dto.PurchaseRequest;
import com.aks.cashback_rewards.dto.PurchaseResponse;
import com.aks.cashback_rewards.exception.PurchaseNotFoundException;
import com.aks.cashback_rewards.model.Purchase;
import com.aks.cashback_rewards.model.PurchaseCategory;
import com.aks.cashback_rewards.repository.PurchaseRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CashbackServiceTests {

	@Mock
	private PurchaseRepository purchaseRepository;

	private CashbackService cashbackService;

	@BeforeEach
	void setUp() {
		var properties = new CashbackProperties(new BigDecimal("1.0"),
				Map.of(PurchaseCategory.GROCERIES, new BigDecimal("3.0"),
						PurchaseCategory.TRAVEL, new BigDecimal("5.0")));
		cashbackService = new CashbackService(purchaseRepository, properties);
	}

	@ParameterizedTest(name = "{1} spent on {0} at {2}% earns {3}")
	@CsvSource({
			"GROCERIES, 100.00, 3.0, 3.00",
			"TRAVEL,    250.50, 5.0, 12.53", // 12.525 rounds half up
			"OTHER,     100.00, 1.0, 1.00",  // no configured rate, uses the default
			"OTHER,       0.49, 1.0, 0.00",  // rounds down to nothing
			"OTHER,       0.50, 1.0, 0.01",
	})
	void calculatesCashback(PurchaseCategory category, BigDecimal amount, BigDecimal rate, BigDecimal cashback) {
		when(purchaseRepository.save(any(Purchase.class))).thenAnswer(call -> call.getArgument(0));

		PurchaseResponse response = cashbackService.recordPurchase(
				new PurchaseRequest("card-1", "Some Shop", category, amount, LocalDate.of(2025, 1, 15)));

		assertThat(response.cashbackRate()).isEqualByComparingTo(rate);
		assertThat(response.cashbackAmount()).isEqualTo(cashback);
	}

	@Test
	void unknownPurchaseThrows() {
		when(purchaseRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> cashbackService.getPurchase(99L)).isInstanceOf(PurchaseNotFoundException.class);
	}

}
