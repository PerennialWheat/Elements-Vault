package com.tac5studios.elementsvault.event;

import com.tac5studios.elementsvault.shop.ShopInfo;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** Fired on the NeoForge game bus after a player shop or server shop is created. */
public class ShopCreatedEvent extends Event {

    private final ShopInfo shop;
    @Nullable
    private final UUID actor;

    public ShopCreatedEvent(ShopInfo shop, @Nullable UUID actor) {
        this.shop = shop;
        this.actor = actor;
    }

    public ShopInfo shop() {
        return shop;
    }

    /** The player who created it, or null when created from console. */
    @Nullable
    public UUID actor() {
        return actor;
    }
}
