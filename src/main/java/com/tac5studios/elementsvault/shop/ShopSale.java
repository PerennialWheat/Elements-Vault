package com.tac5studios.elementsvault.shop;

import com.tac5studios.elementsvault.Cause;
import com.tac5studios.elementsvault.Money;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * One shop trade as it is about to be settled: who is trading, what is moving and how much money
 * changes hands. Built after the quantity is fixed, so {@code quantity} and {@code total} are the
 * actual amounts of this trade (a partial fill can be smaller than {@code requestedQuantity}).
 *
 * @param tradeId           unique id for this trade attempt, for idempotency keys and receipts
 * @param source            who runs the shop
 * @param owner             the shop owner, or null for server shops
 * @param type              per-trade direction: BUY when customers buy, SELL when customers sell (never BOTH)
 * @param positions         the shop's blocks
 * @param offerKey          the listing's key
 * @param item              one of the traded item
 * @param per               items per bundle the bundle price is quoted for
 * @param quantity          actual number of items traded
 * @param requestedQuantity number of items the customer asked for
 * @param bundlePrice       price per bundle of {@code per} items
 * @param total             money that changes hands for {@code quantity} items
 * @param customer          the player trading with the shop
 * @param customerBought    true when the customer bought, false when the customer sold
 */
public record ShopSale(UUID tradeId, ShopSource source, String shopId, String shopName, @Nullable UUID owner,
                       ShopType type, List<ShopPosition> positions, String offerKey, ItemStack item, int per,
                       int quantity, int requestedQuantity, Money bundlePrice, Money total, UUID customer,
                       boolean customerBought, Cause cause) {

    public ShopSale {
        positions = List.copyOf(positions);
        item = item == null ? ItemStack.EMPTY : item.copy();
    }

    @Override
    public ItemStack item() {
        return item.copy();
    }

    /** True for a server shop. */
    public boolean server() {
        return source == ShopSource.SERVER;
    }
}
