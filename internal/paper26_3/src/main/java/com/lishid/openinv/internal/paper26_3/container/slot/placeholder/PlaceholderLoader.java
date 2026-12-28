package com.lishid.openinv.internal.paper26_3.container.slot.placeholder;

import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.NullMarked;

import java.util.LinkedHashSet;

@NullMarked
public class PlaceholderLoader extends com.lishid.openinv.internal.paper26_4.container.slot.placeholder.PlaceholderLoader {

  @Override
  protected TooltipDisplay createHiddenTooltip() {
    return new TooltipDisplay(true, new LinkedHashSet<>());
  }

}
