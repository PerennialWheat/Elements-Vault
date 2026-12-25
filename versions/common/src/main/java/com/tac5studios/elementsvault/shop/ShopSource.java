package com.tac5studios.elementsvault.shop;

/** Who runs a shop. */
public enum ShopSource {
    /** A player shop with an owner and a container. */
    PLAYER,
    /**
     * A server-run shop with no owner. Most server shops have no container; an admin container
     * shop is also reported as SERVER and carries its container positions.
     */
    SERVER
}
