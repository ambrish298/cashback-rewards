package com.aks.cashback_rewards.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.aks.cashback_rewards.config.CashbackProperties;
import com.aks.cashback_rewards.dto.CashbackSummary;
import com.aks.cashback_rewards.dto.PurchaseRequest;
import com.aks.cashback_rewards.dto.PurchaseResponse;
import com.aks.cashback_rewards.exception.PurchaseNotFoundException;
import com.aks.cashback_rewards.model.Purchase;
import com.aks.cashback_rewards.repository.PurchaseRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CashbackService {

	private final PurchaseRepository purchaseRepository;

	private final CashbackProperties cashbackProperties;

	public CashbackService(PurchaseRepository purchaseRepository, CashbackProperties cashbackProperties) {
		this.purchaseRepository = purchaseRepository;
		this.cashbackProperties = cashbackProperties;
	}

	@Transactional
	public PurchaseResponse recordPurchase(PurchaseRequest request) {
		BigDecimal rate = cashbackProperties.rateFor(request.category());
		BigDecimal cashback = calculateCashback(request.amount(), rate);
		Purchase purchase = new Purchase(request.cardId(), request.merchant(), request.category(), request.amount(),
				request.purchaseDate(), rate, cashback);
		return PurchaseResponse.from(purchaseRepository.save(purchase));
	}

	public PurchaseResponse getPurchase(Long id) {
		return purchaseRepository.findById(id)
				.map(PurchaseResponse::from)
				.orElseThrow(() -> new PurchaseNotFoundException(id));
	}

	/** Returns zero totals for a card with no purchases. */
	public CashbackSummary getSummary(String cardId) {
		var totals = purchaseRepository.findTotalsByCardId(cardId);
		return new CashbackSummary(cardId, totals.getPurchaseCount(), orZero(totals.getTotalSpent()),
				orZero(totals.getTotalCashback()));
	}

	private static BigDecimal calculateCashback(BigDecimal amount, BigDecimal ratePercent) {
		return amount.multiply(ratePercent).movePointLeft(2).setScale(2, RoundingMode.HALF_UP);
	}

	private static BigDecimal orZero(BigDecimal value) {
		return value == null ? BigDecimal.ZERO : value;
	}

}
