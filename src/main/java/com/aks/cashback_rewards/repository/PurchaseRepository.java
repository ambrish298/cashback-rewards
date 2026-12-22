package com.aks.cashback_rewards.repository;

import java.math.BigDecimal;

import com.aks.cashback_rewards.model.Purchase;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PurchaseRepository extends JpaRepository<Purchase, Long> {

	/** Totals for a card; the sums are null when the card has no purchases. */
	@Query("""
			select count(p) as purchaseCount, sum(p.amount) as totalSpent, sum(p.cashbackAmount) as totalCashback
			from Purchase p
			where p.cardId = :cardId
			""")
	CardTotals findTotalsByCardId(@Param("cardId") String cardId);

	interface CardTotals {

		long getPurchaseCount();

		BigDecimal getTotalSpent();

		BigDecimal getTotalCashback();

	}

}
