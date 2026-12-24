package com.tac5studios.elementsvault.shop;

import net.minecraft.server.level.ServerPlayer;

/**
 * Optional handler for {@code /shop toggle ...} commands. An economy integration can register one
 * to apply its own access rules and messages while keeping the same command surface.
 */
public interface ShopToggleHandler {

    void visibility(ServerPlayer player, boolean visible);

    void hologram(ServerPlayer player, boolean visible);

    void preview(ServerPlayer player, boolean visible);
}
