package com.github.jikoo.openinv.internal.spigot26_3.player;

import com.github.jikoo.openinv.internal.container.slot.InventoryFactory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import org.jspecify.annotations.NullMarked;

import java.util.logging.Logger;

/**
 * As of 26.4, value input and output accept a different type of registry provider. The code is identical, but it must be
 * compiled against the older version.
 */
@NullMarked
public class PlayerManager extends com.github.jikoo.openinv.internal.spigot26_4.player.PlayerManager {

  public PlayerManager(
      Logger logger,
      InventoryFactory<ServerPlayer, ItemStack, Container, Slot, EquipmentSlot> factory
  ) {
    super(logger, factory);
  }

  @Override
  protected ValueInput createValueInput(ProblemReporter reporter, ServerPlayer player, CompoundTag tag) {
    return TagValueInput.create(reporter, player.registryAccess(), tag);
  }

  @Override
  protected TagValueOutput createValueOutput(ProblemReporter reporter, ServerPlayer player) {
    return TagValueOutput.createWithContext(reporter, player.registryAccess());
  }

}
