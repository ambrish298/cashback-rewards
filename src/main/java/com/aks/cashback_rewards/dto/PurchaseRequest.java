package com.aks.cashback_rewards.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.aks.cashback_rewards.model.PurchaseCategory;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * @param cardId internal card identifier or token, never the actual card number
 */
public record PurchaseRequest(
		@NotBlank @Size(max = 64) String cardId,
		@NotBlank @Size(max = 100) String merchant,
		@NotNull PurchaseCategory category,
		@NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal amount,
		@NotNull @PastOrPresent LocalDate purchaseDate) {
}
