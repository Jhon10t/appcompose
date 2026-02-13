package com.monnet.wallet.domain.model;

/**
 * Domain exception for insufficient balance scenarios
 */
public class InsufficientBalanceException extends RuntimeException {
    
    public InsufficientBalanceException(String message) {
        super(message);
    }
}
