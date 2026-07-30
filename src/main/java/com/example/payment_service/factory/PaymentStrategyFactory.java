package com.example.payment_service.factory;

import com.example.payment_service.entity.PaymentMethod;
import com.example.payment_service.strategy.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PaymentStrategyFactory {
    private final UpiPaymentStrategy upiStrategy;
    private final CardPaymentStrategy cardStrategy;
    private final WalletPaymentStrategy walletStrategy;
    private final NetBankingPaymentStrategy netBankingStrategy;

    public PaymentStrategy getStrategy(PaymentMethod paymentMethod) {
        return switch (paymentMethod) {
            case UPI -> upiStrategy;
            case CARD -> cardStrategy;
            case WALLET -> walletStrategy;
            case NET_BANKING -> netBankingStrategy;
        };
    }
}
