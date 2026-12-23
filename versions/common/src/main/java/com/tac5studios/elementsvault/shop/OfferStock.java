package com.tac5studios.elementsvault.shop;

/**
 * Live stock for one listing.
 * Player shops: {@code inShop} and {@code inVault} are the container and linked vault counts,
 * {@code available} is what buyers can get now (container plus vault when overflow sales are on),
 * {@code room} is how many more a SELL listing can take, and {@code capacity} is the free space
 * for the item in the shop (container plus vault when overflow sales are on) for any listing type.
 * Server shops: {@code inShop} and {@code available} are the stock left (Integer.MAX_VALUE when
 * unlimited), {@code inVault} is 0, and {@code room} and {@code capacity} are the stock left for
 * SELL listings.
 */
public record OfferStock(String key, int inShop, int inVault, int available, int room, int capacity) {

    /** Backwards compatible constructor: capacity mirrors room. */
    public OfferStock(String key, int inShop, int inVault, int available, int room) {
        this(key, inShop, inVault, available, room, room);
    }

    /** True when a server shop has no stock limit (stock limits off or the row is unlimited). */
    public boolean unlimited() {
        return available == Integer.MAX_VALUE;
    }
}
