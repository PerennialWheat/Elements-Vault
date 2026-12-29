package com.tac5studios.elementsvault.shop;

import com.tac5studios.elementsvault.Money;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * One listing in a shop: an item and up to two prices.
 * <p>
 * {@code buyPrice} is what a customer pays the shop; {@code sellPrice} is what the shop pays a
 * customer. Either side may be null, so one listing can be buy-only, sell-only or both. A price
 * of zero is a free side when the economy allows free prices. {@code per} is the bundle size both
 * prices are quoted for. {@code wanted} caps how many more items a shop will buy; use
 * {@link #UNLIMITED} for no cap.
 *
 * @param item       one of the item; empty when it can't be read (its mod was removed)
 * @param buyPrice   price per bundle a customer pays; null when the shop doesn't sell this
 * @param sellPrice  price per bundle the shop pays; null when the shop doesn't buy this
 * @param per        items per bundle
 * @param dailyLimit player shops: most one player may buy per day, 0 = none
 * @param enabled    owner's on/off switch for the listing
 * @param wanted     most items a shop will still buy; {@link #UNLIMITED} for no cap, 0 = none
 */
public record ShopOffer(String key, ItemStack item, @Nullable Money buyPrice, @Nullable Money sellPrice,
                        int per, int dailyLimit, boolean enabled, int wanted) {

    /** No cap on how many items a shop will buy. */
    public static final int UNLIMITED = Integer.MAX_VALUE;

    public ShopOffer {
        item = item == null ? ItemStack.EMPTY : item.copy();
    }

    @Override
    public ItemStack item() {
        return item.copy();
    }

    /**
     * Single-price constructor kept for source compatibility. The price is treated as the buy
     * side; use the canonical constructor or a side-specific helper for sell or two-way offers.
     */
    @Deprecated
    public ShopOffer(String key, ItemStack item, @Nullable Money price, int per, int dailyLimit,
                     boolean enabled, int wanted) {
        this(key, item, price, null, per, dailyLimit, enabled, wanted);
    }

    /** The item's registry id, e.g. minecraft:diamond or create:andesite_alloy. Null for an unreadable item. */
    @Nullable
    public ResourceLocation itemId() {
        return item.isEmpty() ? null : BuiltInRegistries.ITEM.getKey(item.getItem());
    }

    /** The item's display name. Empty for an unreadable item. */
    public String itemName() {
        return item.isEmpty() ? "" : item.getHoverName().getString();
    }

    /** True when the item is modded or carries components beyond a plain stack of the item. */
    public boolean custom() {
        if (item.isEmpty()) return false;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item.getItem());
        if (!"minecraft".equals(id.getNamespace())) return true;
        return !ItemStack.isSameItemSameComponents(item, new ItemStack(item.getItem()));
    }

    /** The item's data components beyond the item's defaults (empty for a plain stack). */
    public DataComponentPatch components() {
        return item.isEmpty() ? DataComponentPatch.EMPTY : item.getComponentsPatch();
    }

    public int maxStackSize() {
        return item.isEmpty() ? 0 : item.getMaxStackSize();
    }

    /** True when a buy price is set, including a free (zero) price. */
    public boolean hasBuyPrice() {
        return buyPrice != null;
    }

    /** True when a sell price is set, including a free (zero) price. */
    public boolean hasSellPrice() {
        return sellPrice != null;
    }

    /** True when the buy side is set to zero. */
    public boolean buyFree() {
        return buyPrice != null && buyPrice.amount().signum() == 0;
    }

    /** True when the sell side is set to zero. */
    public boolean sellFree() {
        return sellPrice != null && sellPrice.amount().signum() == 0;
    }

    /** True when customers can buy this listing now. Zero prices count only with free prices on. */
    public boolean buyListed() {
        return buyListed(false);
    }

    /** True when customers can buy this listing now. */
    public boolean buyListed(boolean allowFree) {
        return enabled && !item.isEmpty() && usable(buyPrice, allowFree);
    }

    /** True when customers can sell this listing to the shop now. Zero prices count only with free prices on. */
    public boolean sellListed() {
        return sellListed(false);
    }

    /** True when customers can sell this listing to the shop now. */
    public boolean sellListed(boolean allowFree) {
        return enabled && !item.isEmpty() && usable(sellPrice, allowFree);
    }

    /** True when the listing is enabled and at least one side can be traded. */
    public boolean listed() {
        return listed(false);
    }

    /** True when the listing is enabled and at least one side can be traded. */
    public boolean listed(boolean allowFree) {
        return buyListed(allowFree) || sellListed(allowFree);
    }

    /**
     * Legacy helper: true when either side has a positive price.
     * Prefer {@link #buyListed(boolean)} or {@link #sellListed(boolean)} for trade checks.
     */
    public boolean priced() {
        return positive(buyPrice) || positive(sellPrice);
    }

    /**
     * Legacy convenience accessor for single-price consumers: the buy price when set, otherwise
     * the sell price. New code should use {@link #buyPrice()} and {@link #sellPrice()}.
     */
    @Nullable
    public Money price() {
        return buyPrice != null ? buyPrice : sellPrice;
    }

    /** True when the wanted cap is off. */
    public boolean unlimitedWanted() {
        return wanted == UNLIMITED || wanted < 0;
    }

    /** How many more items the shop will buy, or {@link #UNLIMITED} when there is no cap. */
    public int wantedLeft() {
        return unlimitedWanted() ? UNLIMITED : Math.max(0, wanted);
    }

    private static boolean positive(@Nullable Money price) {
        return price != null && price.amount().signum() > 0;
    }

    private static boolean usable(@Nullable Money price, boolean allowFree) {
        if (price == null) return false;
        int sign = price.amount().signum();
        return sign > 0 || (allowFree && sign == 0);
    }
}
