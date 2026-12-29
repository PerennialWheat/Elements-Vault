package com.tac5studios.elementsvault.shop;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

/**
 * Read only view of the shops on the server: player shops and server shops, with their listings
 * and live stock. Get it from {@link com.tac5studios.elementsvault.EconomyService#shopRegistry()}.
 * <p>
 * Call on the server thread. Stock is only read for loaded chunks; a player shop in an unloaded
 * chunk still lists its offers, but has no stock snapshot.
 */
@SuppressWarnings("unused") // public API, called by other mods
public interface ShopRegistry {

    /** Every player shop. */
    List<ShopInfo> playerShops();

    /** Every server shop. */
    List<ShopInfo> serverShops();

    /** A player shop by its id. */
    Optional<ShopInfo> playerShop(String id);

    /** A server shop by its id (the lower-case name used in commands). */
    Optional<ShopInfo> serverShop(String id);

    /** The player shop or server shop linked to this block, if any. */
    Optional<ShopInfo> at(ResourceKey<Level> dimension, BlockPos pos);

    /** Live stock for a shop. Empty when the shop is gone, or for a player shop whose chunk isn't loaded. */
    Optional<StockSnapshot> stock(ShopInfo shop);
}
