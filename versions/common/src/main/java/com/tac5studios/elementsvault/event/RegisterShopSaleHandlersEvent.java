package com.tac5studios.elementsvault.event;

import com.tac5studios.elementsvault.shop.ShopSaleHandler;
import net.neoforged.bus.api.Event;

import java.util.function.Consumer;

/**
 * Fired on the NeoForge game bus when the server starts, before shops load.
 * Add a handler that settles shop trades through your money system.
 * Ignored when the owner turned off api.external_backends.
 */
public class RegisterShopSaleHandlersEvent extends Event {

    private final Consumer<ShopSaleHandler> sink;

    public RegisterShopSaleHandlersEvent(Consumer<ShopSaleHandler> sink) {
        this.sink = sink;
    }

    public void register(ShopSaleHandler handler) {
        sink.accept(handler);
    }
}
