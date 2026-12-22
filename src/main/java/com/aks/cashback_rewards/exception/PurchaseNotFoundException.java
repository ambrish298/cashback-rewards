package com.aks.cashback_rewards.exception;

public class PurchaseNotFoundException extends RuntimeException {

	public PurchaseNotFoundException(Long id) {
		super("Purchase " + id + " not found");
	}

}
