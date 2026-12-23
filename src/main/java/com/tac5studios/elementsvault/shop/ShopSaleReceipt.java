package com.tac5studios.elementsvault.shop;

import com.tac5studios.elementsvault.Money;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;

/**
 * A completed shop trade, reported after the items and money have both moved.
 *
 * @param sale           the trade that completed
 * @param gross          money that changed hands (same as {@link ShopSale#total()})
 * @param tax            tax collected from the sale, or zero when none
 * @param reference      the handler's reference for the money movement (e.g. ledger transaction id)
 * @param postTradeStock stock of the traded item left in the shop after the trade
 * @param occurredAt     when the trade completed
 * @param handlerId      id of the handler that settled the money, or null for the built-in flow
 */
public record ShopSaleReceipt(ShopSale sale, Money gross, Money tax, @Nullable String reference,
                              int postTradeStock, Instant occurredAt, @Nullable String handlerId) {

    public ShopSaleReceipt {
        gross = gross == null ? sale.total() : gross;
        tax = tax == null ? sale.total().currency().zero() : tax;
        occurredAt = occurredAt == null ? Instant.now() : occurredAt;
    }
}
