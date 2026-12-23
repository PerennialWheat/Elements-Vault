package com.tac5studios.elementsvault.shop;

/**
 * Live stock for one listing.
 * Player shops: {@code inShop} and {@code inVault} are the container and linked vault counts,
 * {@code available} is what customers can buy now (container plus vault when overflow sales are on),
 * {@code room} is how many more the shop will buy, and {@code capacity} is the free space for the
 * item in the shop (container plus vault when overflow sales are on). A two-way listing can have
 * both {@code available} and {@code room}/{@code capacity} at once.
 * Server shops: {@code inShop} and {@code available} are the sellable stock left (Integer.MAX_VALUE
 * when unlimited), {@code inVault} is 0, and {@code room} and {@code capacity} are the buyback room
 * left (Integer.MAX_VALUE when unlimited).
 */
public record OfferStock(String key, int inShop, int inVault, int available, int room, int capacity) {

    /** Backwards compatible constructor: capacity mirrors room. */
    public OfferStock(String key, int inShop, int inVault, int available, int room) {
        this(key, inShop, inVault, available, room, room);
    }

    /** True when either side of a server shop offer is unlimited (stock limits off or the row is unlimited). */
    public boolean unlimited() {
        return available == Integer.MAX_VALUE || room == Integer.MAX_VALUE;
    }
}
