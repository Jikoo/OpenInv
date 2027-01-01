package com.github.jikoo.openinv.internal.spigot26_1.container.slot.placeholder;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PlaceholderLoader extends com.github.jikoo.openinv.internal.spigot26_3.container.slot.placeholder.PlaceholderLoader {

  @Override
  protected Item getWhiteBanner() {
    return Items.WHITE_BANNER;
  }

  @Override
  protected Item getWhiteGlassPane() {
    return Items.WHITE_STAINED_GLASS_PANE;
  }

}
