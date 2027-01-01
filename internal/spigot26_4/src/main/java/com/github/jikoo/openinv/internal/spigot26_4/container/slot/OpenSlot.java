package com.github.jikoo.openinv.internal.spigot26_4.container.slot;

import net.minecraft.world.Container;
import net.minecraft.world.inventory.ShulkerBoxSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NullMarked;

/**
 * A basic {@link Slot} that can be constructed on all supported versions.
 *
 * <p>As of 26.4, the {@code Slot} constructor requires a section, which does not exist in older versions. As the
 * adapters for older versions share this code, neither constructor can be called directly. The constructor of
 * {@link ShulkerBoxSlot} is the same in all versions, and its only other feature is a placement restriction, which is
 * removed here.</p>
 */
@NullMarked
public class OpenSlot extends ShulkerBoxSlot {

  public OpenSlot(Container container, int index, int x, int y) {
    super(container, index, x, y);
  }

  @Override
  public boolean mayPlace(ItemStack itemStack) {
    return true;
  }

}
