package com.tac5studios.elementsvault.shop;

import com.tac5studios.elementsvault.Money;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Settles the money for shop trades. Register one with
 * {@link com.tac5studios.elementsvault.event.RegisterShopSaleHandlersEvent}.
 * <p>
 * A handler that takes a sale replaces the provider's built-in money flow: it pays the shop owner
 * (or the server) and collects any sales tax. The provider still moves the items, keeps stock,
 * runs its checks and fires the sale events.
 * <p>
 * A handler can also say how much the shop side can pay right now, so a trade can be scaled down
 * to an amount the shop can afford.
 */
public interface ShopSaleHandler {

    /**
     * Optional paid trade path. Callbacks and completions run on the server thread.
     * Reserve exactly once before commit. A normal failure promises no committed payment.
     * Exceptional completion after reservation is ambiguous and requires reconciliation.
     */
    interface Deferred {
        java.util.concurrent.CompletionStage<Money> funds(ShopSale requested);
        java.util.concurrent.CompletionStage<ShopSaleSettlement> settleReserved(
                ShopSale sale, java.util.function.BooleanSupplier reserve);
        void delivered(java.util.UUID tradeId);
    }


    /** e.g. mymod:ledger_shops */
    ResourceLocation id();

    /** True when the owning mod is installed and ready. */
    default boolean isAvailable() {
        return true;
    }

    /** True when this handler settles this sale. The first registered matching handler is used. */
    default boolean handles(ShopSale sale) {
        return isAvailable();
    }

    /**
     * How much the shop side can pay for this sale right now (customer sells to the shop).
     * Return null when the shop has no spending limit for this sale (for example an unlimited
     * server shop) or when the shop side is not paying. Return zero when it cannot pay anything.
     */
    @Nullable
    default Money maxSpend(ShopSale sale) {
        return null;
    }

    /**
     * Optional display-only equivalent of maxSpend. A completed null is unlimited.
     * Empty selects maxSpend. Copy any identifiers needed before leaving the game thread.
     */
    default java.util.Optional<java.util.concurrent.CompletionStage<Money>> previewMaxSpend(ShopSale sale) {
        return java.util.Optional.empty();
    }

    /** Moves the money for the sale. Called before the items are handed over. */
    ShopSaleSettlement settle(ShopSale sale);

    /** Called after the items and money have both moved, when the trade completed. */
    default void afterSale(ShopSale sale, ShopSaleReceipt receipt) {}
}
