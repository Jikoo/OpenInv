package com.github.jikoo.openinv.internal.spigot26_3;

import com.github.jikoo.openinv.lang.LanguageManager;
import com.github.jikoo.openinv.internal.container.slot.InventoryFactory;
import com.github.jikoo.openinv.internal.spigot26_3.container.slot.placeholder.PlaceholderLoader;
import com.github.jikoo.openinv.internal.spigot26_3.player.PlayerManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NullMarked;

import java.util.logging.Logger;

@NullMarked
public class InternalAccessor extends com.github.jikoo.openinv.internal.spigot26_4.InternalAccessor {

  public InternalAccessor(Logger logger, LanguageManager lang) {
    super(logger, lang);
  }

  @Override
  protected PlayerManager createPlayerManager(
      Logger logger,
      InventoryFactory<ServerPlayer, ItemStack, Container, Slot, EquipmentSlot> factory
  ) {
    return new PlayerManager(logger, factory);
  }

  @Override
  protected PlaceholderLoader createPlaceholderLoader() {
    return new PlaceholderLoader();
  }

}
