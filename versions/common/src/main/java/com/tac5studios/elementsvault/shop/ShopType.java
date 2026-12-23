package com.tac5studios.elementsvault.shop;

/** Which way a shop trades. BUY and SELL describe a customer's side; BOTH offers both. */
public enum ShopType {
    /** Customers buy from the shop. */
    BUY,
    /** Customers sell to the shop. */
    SELL,
    /** Customers can buy from and sell to the shop. */
    BOTH;

    /** True when customers can buy from this shop. */
    public boolean hasBuySide() {
        return this == BUY || this == BOTH;
    }

    /** True when customers can sell to this shop. */
    public boolean hasSellSide() {
        return this == SELL || this == BOTH;
    }

    /** The type for a shop with these sides. Neither side falls back to BUY. */
    public static ShopType of(boolean buy, boolean sell) {
        if (buy && sell) return BOTH;
        return sell ? SELL : BUY;
    }
}
