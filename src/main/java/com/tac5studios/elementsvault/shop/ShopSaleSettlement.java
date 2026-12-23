package com.tac5studios.elementsvault.shop;

import com.tac5studios.elementsvault.Money;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * What a {@link ShopSaleHandler} reports after moving the money for a trade.
 *
 * @param success   true when the money moved
 * @param tax       tax collected from the sale, if any
 * @param reference the handler's own reference for the money movement (e.g. a ledger transaction id)
 * @param message   readable failure reason, empty on success
 */
public record ShopSaleSettlement(boolean success, @Nullable Money tax, @Nullable String reference,
                                 Component message) {

    public ShopSaleSettlement {
        message = message == null ? Component.empty() : message;
    }

    public static ShopSaleSettlement ok(@Nullable Money tax, @Nullable String reference) {
        return new ShopSaleSettlement(true, tax, reference, Component.empty());
    }

    public static ShopSaleSettlement fail(Component message) {
        return new ShopSaleSettlement(false, null, null, message);
    }

    public static ShopSaleSettlement fail() {
        return fail(Component.empty());
    }
}
