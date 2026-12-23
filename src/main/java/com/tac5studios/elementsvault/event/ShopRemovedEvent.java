package com.tac5studios.elementsvault.event;

import com.tac5studios.elementsvault.shop.ShopInfo;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** Fired on the NeoForge game bus after a player shop or server shop is removed. */
public class ShopRemovedEvent extends Event {

    private final ShopInfo shop;
    @Nullable
    private final UUID actor;

    public ShopRemovedEvent(ShopInfo shop, @Nullable UUID actor) {
        this.shop = shop;
        this.actor = actor;
    }

    /** The shop as it was just before removal. */
    public ShopInfo shop() {
        return shop;
    }

    /** The player who removed it, or null when removed from console. */
    @Nullable
    public UUID actor() {
        return actor;
    }
}
