package com.tac5studios.elementsvault.shop;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Read only view of the shops on the server: player shops and server shops, with their listings
 * and live stock. Get it from {@link com.tac5studios.elementsvault.EconomyService#shopRegistry()}.
 * <p>
 * Call on the server thread. Stock is only read for loaded chunks; a player shop in an unloaded
 * chunk still lists its offers, but has no stock snapshot.
 */
public interface ShopRegistry {

    /**
     * Whether the last load included every shop of this source, even in unloaded chunks.
     * Only a complete snapshot may be used to infer deletion from absence.
     */
    default boolean snapshotComplete(ShopSource source) {
        return false;
    }

    /** Every player-run shop. */
    List<ShopInfo> playerShops();

    /** Every server shop, including container-backed admin shops. */
    List<ShopInfo> serverShops();

    /** Every player shop and server shop. */
    default List<ShopInfo> all() {
        List<ShopInfo> out = new ArrayList<>(playerShops());
        out.addAll(serverShops());
        return out;
    }

    /** A player-run shop by its id. */
    Optional<ShopInfo> playerShop(String id);

    /**
     * A server shop by its id: a plain server shop (the lower-case name used in commands) or a
     * container-backed admin shop (its shop id).
     */
    Optional<ShopInfo> serverShop(String id);

    /** The player shop or server shop linked to this block, if any. */
    Optional<ShopInfo> at(ResourceKey<Level> dimension, BlockPos pos);

    /** Shops with a block in this chunk. */
    default List<ShopInfo> shopsInChunk(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
        int minX = chunkX << 4, minZ = chunkZ << 4;
        return shopsInBox(dimension, minX, Integer.MIN_VALUE, minZ, minX + 15, Integer.MAX_VALUE, minZ + 15);
    }

    /** Shops with a block inside this box (corners inclusive). */
    default List<ShopInfo> shopsInBox(ResourceKey<Level> dimension, int minX, int minY, int minZ,
                                      int maxX, int maxY, int maxZ) {
        List<ShopInfo> out = new ArrayList<>();
        for (ShopInfo shop : all()) {
            if (shop.positions().stream().anyMatch(p -> p.dimension().equals(dimension)
                    && inBox(p.pos(), minX, minY, minZ, maxX, maxY, maxZ))) {
                out.add(shop);
            }
        }
        return out;
    }

    private static boolean inBox(BlockPos pos, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        return pos.getX() >= minX && pos.getX() <= maxX
                && pos.getY() >= minY && pos.getY() <= maxY
                && pos.getZ() >= minZ && pos.getZ() <= maxZ;
    }

    /**
     * Server thread only. True only for a confirmed replacement of a bound shop container.
     * Unloaded positions, legacy shops and providers without identity tracking return false.
     */
    default boolean containerReplaced(ShopInfo shop) {
        return false;
    }

    /**
     * Live stock for a shop. Empty when the shop is gone, or for a player shop whose chunk isn't
     * loaded. A container-backed admin shop reports unlimited stock ({@code Integer.MAX_VALUE})
     * without reading its container.
     */
    Optional<StockSnapshot> stock(ShopInfo shop);
}
