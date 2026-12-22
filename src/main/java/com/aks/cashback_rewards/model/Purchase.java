package com.aks.cashback_rewards.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

/**
 * A card purchase together with the cashback it earned. The rate is stored so that later
 * changes to the configured rates do not affect past purchases.
 */
@Entity
@Table(name = "purchases", indexes = @Index(name = "idx_purchases_card_id", columnList = "card_id"))
public class Purchase {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "card_id", nullable = false, length = 64)
	private String cardId;

	@Column(nullable = false, length = 100)
	private String merchant;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private PurchaseCategory category;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal amount;

	@Column(nullable = false)
	private LocalDate purchaseDate;

	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal cashbackRate;

	@Column(nullable = false, precision = 12, scale = 2)
	private BigDecimal cashbackAmount;

	protected Purchase() {
		// for JPA
	}

	public Purchase(String cardId, String merchant, PurchaseCategory category, BigDecimal amount,
			LocalDate purchaseDate, BigDecimal cashbackRate, BigDecimal cashbackAmount) {
		this.cardId = cardId;
		this.merchant = merchant;
		this.category = category;
		this.amount = amount;
		this.purchaseDate = purchaseDate;
		this.cashbackRate = cashbackRate;
		this.cashbackAmount = cashbackAmount;
	}

	public Long getId() {
		return id;
	}

	public String getCardId() {
		return cardId;
	}

	public String getMerchant() {
		return merchant;
	}

	public PurchaseCategory getCategory() {
		return category;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public LocalDate getPurchaseDate() {
		return purchaseDate;
	}

	public BigDecimal getCashbackRate() {
		return cashbackRate;
	}

	public BigDecimal getCashbackAmount() {
		return cashbackAmount;
	}

}
