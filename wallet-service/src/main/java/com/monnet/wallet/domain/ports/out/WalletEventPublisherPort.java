package com.monnet.wallet.domain.ports.out;

import com.monnet.common.events.PaymentEvent;
import reactor.core.publisher.Mono;

public interface WalletEventPublisherPort {
    Mono<Void> publishPaymentConfirmed(PaymentEvent event);
    Mono<Void> publishPaymentRejected(PaymentEvent event);
}
