package com.aks.cashback_rewards.controller;

import java.net.URI;

import com.aks.cashback_rewards.dto.CashbackSummary;
import com.aks.cashback_rewards.dto.PurchaseRequest;
import com.aks.cashback_rewards.dto.PurchaseResponse;
import com.aks.cashback_rewards.service.CashbackService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class CashbackController {

	private final CashbackService cashbackService;

	public CashbackController(CashbackService cashbackService) {
		this.cashbackService = cashbackService;
	}

	@PostMapping("/purchases")
	public ResponseEntity<PurchaseResponse> recordPurchase(@Valid @RequestBody PurchaseRequest request) {
		PurchaseResponse response = cashbackService.recordPurchase(request);
		return ResponseEntity.created(URI.create("/api/v1/purchases/" + response.id())).body(response);
	}

	@GetMapping("/purchases/{id}")
	public PurchaseResponse getPurchase(@PathVariable("id") Long id) {
		return cashbackService.getPurchase(id);
	}

	@GetMapping("/cards/{cardId}/cashback")
	public CashbackSummary getSummary(@PathVariable("cardId") String cardId) {
		return cashbackService.getSummary(cardId);
	}

}
