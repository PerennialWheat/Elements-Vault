package com.tac5studios.elementsvault.shop;

import com.tac5studios.elementsvault.Money;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * One listing in a shop: an item and its price.
 * BUY shops: price per bundle of {@code per} items. SELL shops: offer per bundle, up to {@code wanted} more items.
 *
 * @param item       one of the item; empty when it can't be read (its mod was removed)
 * @param price      price per bundle; null when the listing isn't priced or its currency isn't installed
 * @param dailyLimit player shops: most one player may trade per day, 0 = none
 * @param wanted     SELL shops: how many more items the shop accepts
 */
public record ShopOffer(String key, ItemStack item, @Nullable Money price, int per, int dailyLimit,
                        boolean enabled, int wanted) {

    public ShopOffer {
        item = item == null ? ItemStack.EMPTY : item.copy();
    }

    @Override
    public ItemStack item() {
        return item.copy();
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

    /** True when the listing has a currency and a price above zero. */
    public boolean priced() {
        return price != null && price.amount().signum() > 0;
    }

    /** True when customers can see and trade this listing. */
    public boolean listed() {
        return enabled && priced() && !item.isEmpty();
    }
}
