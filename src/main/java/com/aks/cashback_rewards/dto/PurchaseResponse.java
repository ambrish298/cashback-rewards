package com.aks.cashback_rewards.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.aks.cashback_rewards.model.Purchase;
import com.aks.cashback_rewards.model.PurchaseCategory;

/**
 * @param cashbackRate rate applied, in percent
 */
public record PurchaseResponse(
		Long id,
		String cardId,
		String merchant,
		PurchaseCategory category,
		BigDecimal amount,
		LocalDate purchaseDate,
		BigDecimal cashbackRate,
		BigDecimal cashbackAmount) {

	public static PurchaseResponse from(Purchase purchase) {
		return new PurchaseResponse(purchase.getId(), purchase.getCardId(), purchase.getMerchant(),
				purchase.getCategory(), purchase.getAmount(), purchase.getPurchaseDate(),
				purchase.getCashbackRate(), purchase.getCashbackAmount());
	}

}
