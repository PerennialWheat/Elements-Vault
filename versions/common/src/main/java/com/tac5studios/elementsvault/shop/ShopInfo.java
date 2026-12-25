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
 * {@code owner} and {@code ownerName} are null for server shops. For player shops {@code owner}
 * is the owning account UUID: a player UUID or a synthetic firm/government account UUID.
 * {@code positions} holds the container blocks (both halves of a double chest) for player shops
 * and admin container shops, or the linked blocks for plain server shops. {@code created} is null
 * when unknown (plain server shops).
 * <p>
 * {@code type} is the shop's trading direction derived from its offers: BUY when only the buy side
 * is offered, SELL when only the sell side is offered, BOTH when both are offered. It may fall back
 * to the shop's creation mode when no offer side is listed.
 * <p>
 * {@code visible} controls whether the shop appears in searches and {@code hologram} whether its
 * floating display is shown. Both default to true.
 */
public record ShopInfo(String id, ShopSource source, @Nullable UUID owner, @Nullable String ownerName,
                       String name, ShopType type, boolean open, List<ShopPosition> positions,
                       @Nullable ShopPosition vault, List<ShopOffer> offers, @Nullable Instant created,
                       boolean visible, boolean hologram) {

    public ShopInfo {
        positions = List.copyOf(positions);
        offers = List.copyOf(offers);
    }

    /** Backwards compatible constructor: visible and hologram default to true. */
    public ShopInfo(String id, ShopSource source, @Nullable UUID owner, @Nullable String ownerName,
                    String name, ShopType type, boolean open, List<ShopPosition> positions,
                    @Nullable ShopPosition vault, List<ShopOffer> offers, @Nullable Instant created) {
        this(id, source, owner, ownerName, name, type, open, positions, vault, offers, created, true, true);
    }

    /** True for a server shop (no owner). */
    public boolean server() {
        return source == ShopSource.SERVER;
    }

    /** The dimension of the shop's first block, or null when it has no block. */
    @Nullable
    public ResourceKey<Level> dimension() {
        return positions.isEmpty() ? null : positions.get(0).dimension();
    }
}
