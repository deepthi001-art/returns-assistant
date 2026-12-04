package com.returnsassistant.orderservice.order;

/** Indian payment methods. Must match the orders_payment_method_valid constraint in the schema. */
public enum PaymentMethod {
    UPI,
    CREDIT_CARD,
    DEBIT_CARD,
    NET_BANKING,
    WALLET,
    CASH_ON_DELIVERY
}
