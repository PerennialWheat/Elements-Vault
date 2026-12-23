package com.tac5studios.elementsvault.event;

import com.tac5studios.elementsvault.shop.ShopInfo;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

import java.util.UUID;

/**
 * Fired on the NeoForge game bus before a player interacts with an existing shop (opening it,
 * trading, managing it, breaking it, opening its container, linking a vault).
 * Cancel it to deny the interaction (region protection, claims, permissions, ...).
 */
public class ShopAccessEvent extends Event implements ICancellableEvent {

    public enum Action {
        /** Open the shop screen. */
        OPEN,
        /** Trade with the shop. */
        TRADE,
        /** Open the owner screen. */
        MANAGE,
        /** Break the shop block. */
        BREAK,
        /** Open the shop's container directly. */
        OPEN_CONTAINER,
        /** Link a stock vault. */
        LINK_VAULT,
        /** Unlink a stock vault. */
        UNLINK_VAULT
    }

    private final UUID player;
    private final ShopInfo shop;
    private final Action action;
    private Component message = Component.empty();

    public ShopAccessEvent(UUID player, ShopInfo shop, Action action) {
        this.player = player;
        this.shop = shop;
        this.action = action;
    }

    public UUID player() {
        return player;
    }

    public ShopInfo shop() {
        return shop;
    }

    public Action action() {
        return action;
    }

    public Component message() {
        return message;
    }

    public void setMessage(Component message) {
        this.message = message == null ? Component.empty() : message;
    }

    public void cancel(Component message) {
        this.message = message == null ? Component.empty() : message;
        setCanceled(true);
    }
}
