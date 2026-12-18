package com.circulink.controller;

import com.circulink.dto.WalletResponse;
import com.circulink.dto.WalletTransactionDto;
import com.circulink.service.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wallet")
@Tag(name = "Wallet", description = "Eco-wallet balance, reward points, and transaction ledger")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    @Operation(summary = "Get wallet summary and recent transactions")
    public ResponseEntity<WalletResponse> getWallet(Authentication auth) {
        return ResponseEntity.ok(walletService.getWalletResponse(auth.getName()));
    }

    @GetMapping("/transactions")
    @Operation(summary = "List wallet transactions")
    public ResponseEntity<List<WalletTransactionDto>> getTransactions(Authentication auth) {
        return ResponseEntity.ok(walletService.getWalletResponse(auth.getName()).getRecentTransactions());
    }
}
