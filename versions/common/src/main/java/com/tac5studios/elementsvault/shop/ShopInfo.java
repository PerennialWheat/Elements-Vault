package com.tac5studios.elementsvault.shop;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * A shop as it's saved: who owns it, where it is, what it offers and whether it's open.
 * Live stock is read separately with {@link ShopRegistry#stock(ShopInfo)}.
 * <p>
 * {@code owner} and {@code ownerName} are null for server shops. {@code positions} holds the
 * container blocks (both halves of a double chest) for player shops, or the linked blocks for
 * server shops. {@code created} is null when unknown (server shops).
 */
public record ShopInfo(String id, ShopSource source, @Nullable UUID owner, @Nullable String ownerName,
                       String name, ShopType type, boolean open, List<ShopPosition> positions,
                       @Nullable ShopPosition vault, List<ShopOffer> offers, @Nullable Instant created) {

    public ShopInfo {
        positions = List.copyOf(positions);
        offers = List.copyOf(offers);
    }

    /** True for a server shop (no owner). */
    public boolean server() {
        return source == ShopSource.SERVER;
    }

    /** The dimension of the shop's first block, or null when it has no block. */
    @Nullable
    public ResourceKey<Level> dimension() {
        return positions.isEmpty() ? null : positions.getFirst().dimension();
    }
}
