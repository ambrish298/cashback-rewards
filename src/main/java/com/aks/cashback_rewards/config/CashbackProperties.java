package com.aks.cashback_rewards.config;

import java.math.BigDecimal;
import java.util.Map;

import com.aks.cashback_rewards.model.PurchaseCategory;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * Cashback rates in percent, e.g. {@code 3.0} means 3%.
 */
@Validated
@ConfigurationProperties("cashback")
public record CashbackProperties(
		@NotNull @PositiveOrZero @DecimalMax("100") @Digits(integer = 3, fraction = 2) BigDecimal defaultRate,
		@DefaultValue Map<PurchaseCategory, @NotNull @PositiveOrZero @DecimalMax("100") @Digits(integer = 3,
				fraction = 2) BigDecimal> rates) {

	public BigDecimal rateFor(PurchaseCategory category) {
		return rates.getOrDefault(category, defaultRate);
	}

}
