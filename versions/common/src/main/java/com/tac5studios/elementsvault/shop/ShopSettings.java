package com.tac5studios.elementsvault.shop;

import java.util.UUID;

/**
 * Display settings for shops and players: whether a shop appears in searches, whether its
 * floating display is shown, and whether a player sees floating shop displays at all.
 * Get it from {@link com.tac5studios.elementsvault.EconomyService#shopSettings()}.
 * <p>
 * Call on the server thread. Callers decide who may change a shop's settings; the API itself
 * trusts the calling mod.
 */
public interface ShopSettings {

    /** Sets whether a shop appears in shop searches. Returns false when the shop isn't found. */
    boolean setVisible(ShopSource source, String shopId, boolean visible);

    /** Sets whether a shop's floating display is shown. Returns false when the shop isn't found. */
    boolean setHologram(ShopSource source, String shopId, boolean hologram);

    /** Whether this player sees floating shop displays, using the given default when unset. */
    boolean previewEnabled(UUID player, boolean defaultVisible);

    /** Sets whether this player sees floating shop displays. */
    void setPreviewEnabled(UUID player, boolean visible);

    /**
     * Changes who owns a player shop. The owner may be any account UUID the economy can resolve,
     * including a player, firm or government account; the caller decides who may make this change.
     * Returns false when the shop isn't found.
     */
    boolean setOwner(ShopSource source, String shopId, UUID owner, String ownerName);
}
