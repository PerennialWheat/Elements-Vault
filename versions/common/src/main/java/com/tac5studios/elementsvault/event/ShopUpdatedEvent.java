package com.tac5studios.elementsvault.event;

import com.tac5studios.elementsvault.shop.ShopInfo;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** Fired on the NeoForge game bus after an existing player shop or server shop changes. */
public class ShopUpdatedEvent extends Event {

    public enum Change {
        RENAMED,
        OPEN_CHANGED,
        OFFER_ADDED,
        OFFER_REMOVED,
        OFFER_CHANGED,
        STOCK_CHANGED,
        VISIBLE_CHANGED,
        HOLOGRAM_CHANGED,
        VAULT_CHANGED,
        LINK_CHANGED,
        OWNER_CHANGED,
        ADMIN_CHANGED
    }

    private final ShopInfo shop;
    private final Change change;
    @Nullable
    private final String offerKey;
    @Nullable
    private final UUID actor;

    public ShopUpdatedEvent(ShopInfo shop, Change change, @Nullable String offerKey, @Nullable UUID actor) {
        this.shop = shop;
        this.change = change;
        this.offerKey = offerKey;
        this.actor = actor;
    }

    /** The shop after the change. */
    public ShopInfo shop() {
        return shop;
    }

    public Change change() {
        return change;
    }

    /** The affected listing, when the change is about one listing. */
    @Nullable
    public String offerKey() {
        return offerKey;
    }

    /** The player who made the change, or null for automatic changes (e.g. a sale). */
    @Nullable
    public UUID actor() {
        return actor;
    }
}
