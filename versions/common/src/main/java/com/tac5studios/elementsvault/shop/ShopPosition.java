package com.tac5studios.elementsvault.shop;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** A block in a shop: the dimension and position. */
public record ShopPosition(ResourceKey<Level> dimension, BlockPos pos) {}
