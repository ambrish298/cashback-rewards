package com.aks.cashback_rewards.dto;

import java.math.BigDecimal;

public record CashbackSummary(String cardId, long purchaseCount, BigDecimal totalSpent, BigDecimal totalCashback) {
}
