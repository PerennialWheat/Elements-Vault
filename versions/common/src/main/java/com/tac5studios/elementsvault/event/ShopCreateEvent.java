package com.tac5studios.elementsvault.event;

import com.tac5studios.elementsvault.shop.ShopSource;
import com.tac5studios.elementsvault.shop.ShopType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

import java.util.List;
import java.util.UUID;

/**
 * Fired on the NeoForge game bus before a shop is created. Cancel it to stop the creation
 * (claim mods, region flags, rank limits, ...). Set a message to tell the player why.
 */
public class ShopCreateEvent extends Event implements ICancellableEvent {

    private final UUID player;
    private final ShopSource source;
    private final ShopType type;
    private final ResourceKey<Level> dimension;
    private final List<BlockPos> positions;
    private Component message = Component.empty();

    public ShopCreateEvent(UUID player, ShopSource source, ShopType type,
                           ResourceKey<Level> dimension, List<BlockPos> positions) {
        this.player = player;
        this.source = source;
        this.type = type;
        this.dimension = dimension;
        this.positions = List.copyOf(positions);
    }

    public UUID player() {
        return player;
    }

    public ShopSource source() {
        return source;
    }

    public ShopType type() {
        return type;
    }

    public ResourceKey<Level> dimension() {
        return dimension;
    }

    public List<BlockPos> positions() {
        return positions;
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
