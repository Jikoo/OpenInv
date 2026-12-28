package com.lishid.openinv.internal.paper26_4.player;

import com.lishid.openinv.internal.ISpecialInventory;
import com.github.jikoo.openinv.internal.container.slot.InventoryFactory;
import com.lishid.openinv.internal.paper26_4.container.BaseOpenInventory;
import com.lishid.openinv.internal.paper26_4.container.OpenEnderChest;
import com.lishid.openinv.internal.paper26_4.container.menu.OpenChestMenu;
import com.github.jikoo.openinv.util.JulLoggerAdapter;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.ChatVisiblity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;

@NullMarked
public class PlayerManager implements com.github.jikoo.openinv.internal.PlayerManager {

  protected final Logger logger;
  protected final InventoryFactory<ServerPlayer, ItemStack, Container, Slot, EquipmentSlot> factory;
  protected @Nullable Field bukkitEntity;

  public PlayerManager(
      Logger logger,
      InventoryFactory<ServerPlayer, ItemStack, Container, Slot, EquipmentSlot> factory
  ) {
    this.logger = logger;
    this.factory = factory;
    try {
      bukkitEntity = Entity.class.getDeclaredField("bukkitEntity");
    } catch (NoSuchFieldException e) {
      logger.warning("Unable to obtain field to inject custom save process - certain player data may be lost when saving!");
      logger.log(java.util.logging.Level.WARNING, e.getMessage(), e);
      bukkitEntity = null;
    }
  }

  public static ServerPlayer getHandle(final Player player) {
    if (player instanceof CraftPlayer craftPlayer) {
      return craftPlayer.getHandle();
    }

    Server server = player.getServer();
    ServerPlayer nmsPlayer = null;

    if (server instanceof CraftServer craftServer) {
      nmsPlayer = craftServer.getHandle().getPlayer(player.getUniqueId());
    }

    if (nmsPlayer == null) {
      // Could use reflection to examine fields, but it's honestly not worth the bother.
      throw new RuntimeException("Unable to fetch EntityPlayer from Player implementation " + player.getClass().getName());
    }

    return nmsPlayer;
  }

  @Override
  public @Nullable Player loadPlayer(final OfflinePlayer offline) {
    if (!(Bukkit.getServer() instanceof CraftServer craftServer)) {
      return null;
    }

    MinecraftServer server = craftServer.getServer();
    ServerLevel worldServer = server.getLevel(Level.OVERWORLD);

    if (worldServer == null) {
      return null;
    }

    // Create a new ServerPlayer.
    ServerPlayer entity = createNewPlayer(server, worldServer, offline);

    // Stop listening for advancement progression - if this is not cleaned up, loading causes a memory leak.
    removeAdvancementListeners(entity);

    // Try to load the player's data.
    if (loadData(server, entity)) {
      // If data is loaded successfully, return the Bukkit entity.
      return entity.getBukkitEntity();
    }

    return null;
  }

  protected ServerPlayer createNewPlayer(
      MinecraftServer server,
      ServerLevel worldServer,
      final OfflinePlayer offline
  ) {
    // See net.minecraft.server.players.PlayerList#canPlayerLogin(ServerLoginPacketListenerImpl, GameProfile)
    // See net.minecraft.server.network.ServerLoginPacketListenerImpl#handleHello(ServerboundHelloPacket)
    GameProfile profile = new GameProfile(offline.getUniqueId(),
        offline.getName() != null ? offline.getName() : offline.getUniqueId().toString()
    );

    ClientInformation dummyInfo = new ClientInformation(
        "en_us",
        1, // Reduce distance just in case.
        ChatVisiblity.HIDDEN, // Don't accept chat.
        false,
        ServerPlayer.DEFAULT_MODEL_CUSTOMIZATION,
        ServerPlayer.DEFAULT_MAIN_HAND,
        true,
        false, // Don't list in player list (not that this player is in the list anyway).
        ParticleStatus.MINIMAL
    );

    ServerPlayer entity = new ServerPlayer(server, worldServer, profile, dummyInfo);

    try {
      injectPlayer(server, entity);
    } catch (IllegalAccessException e) {
      logger.log(
          java.util.logging.Level.WARNING,
          e,
          () -> "Unable to inject ServerPlayer, certain player data may be lost when saving!"
      );
    }

    return entity;
  }

  protected void removeAdvancementListeners(ServerPlayer entity) {
    entity.getAdvancements().clearTriggers();
  }

  protected ValueInput createValueInput(ProblemReporter reporter, ServerPlayer player, CompoundTag tag) {
    return TagValueInput.create(reporter, player.registryAccess(), tag);
  }

  protected ValueOutput createValueOutput(ProblemReporter reporter, ServerPlayer player, CompoundTag tag) {
    return TagValueOutput.createWrappingWithContext(reporter, player.registryAccess(), tag);
  }

  protected boolean loadData(MinecraftServer server, ServerPlayer player) {
    // See CraftPlayer#loadData

    try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(player.problemPath(), new JulLoggerAdapter(logger))) {
      CompoundTag loadedData = server.getPlayerList().playerIo.load(player.nameAndId()).orElse(null);

      if (loadedData == null) {
        // Exceptions with loading are logged.
        return false;
      }

      ValueInput valueInput = createValueInput(scopedCollector, player, loadedData);

      // Read basic data into the player.
      player.load(valueInput);

      // World is not loaded by ServerPlayer#load(CompoundTag) on Paper.
      parseWorld(server, player, valueInput);
    }

    return true;
  }

  protected void parseWorld(
      MinecraftServer server,
      ServerPlayer player,
      ValueInput loadedData
  ) {
    // See PlayerList#placeNewPlayer
    World bukkitWorld;
    Optional<Long> msbs = loadedData.getLong("WorldUUIDMost");
    Optional<Long> lsbs = loadedData.getLong("WorldUUIDLeast");
    if (msbs.isPresent() && lsbs.isPresent()) {
      // Modern Bukkit world.
      bukkitWorld = Bukkit.getServer().getWorld(new UUID(msbs.get(), lsbs.get()));
    } else {
      bukkitWorld = loadedData.getString("world").map(Bukkit::getWorld).orElse(null);
    }
    if (bukkitWorld == null) {
      spawnInDefaultWorld(server, player);
      return;
    }
    player.setServerLevel(((CraftWorld) bukkitWorld).getHandle());
  }

  protected void spawnInDefaultWorld(MinecraftServer server, ServerPlayer player) {
    ServerLevel level = server.getLevel(Level.OVERWORLD);
    if (level != null) {
      // Adjust player to default spawn (in keeping with Paper handling) when world not found.
      LevelData.RespawnData respawnData = getRespawnData(level);
      player.snapTo(getAdjustedSpawnLocation(player, level, respawnData), respawnData.yaw(), 0.0F);
      setServerLevel(player, level);
    } else {
      logger.warning("Tried to load player with invalid world when no fallback was available!");
    }
  }

  protected LevelData.RespawnData getRespawnData(ServerLevel level) {
    return level.getRespawnData();
  }

  protected Vec3 getAdjustedSpawnLocation(
      ServerPlayer player,
      ServerLevel level,
      LevelData.RespawnData respawnData
  ) {
    return Vec3.atBottomCenterOf(player.adjustSpawnLocation(level, respawnData.pos()));
  }

  protected void setServerLevel(ServerPlayer player, ServerLevel level) {
    player.setServerLevel(level);
  }

  protected void injectPlayer(MinecraftServer server, ServerPlayer player) throws IllegalAccessException {
    if (bukkitEntity == null) {
      return;
    }

    bukkitEntity.setAccessible(true);

    bukkitEntity.set(player, new OpenPlayer(server.server, player, this));
  }

  @Override
  public Player inject(Player player) {
    try {
      ServerPlayer nmsPlayer = getHandle(player);
      if (nmsPlayer.getBukkitEntity() instanceof OpenPlayer openPlayer) {
        return openPlayer;
      }

      org.slf4j.Logger logger = LogUtils.getLogger();

      try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(nmsPlayer.problemPath(), logger)) {
        CompoundTag extraData = new CompoundTag();

        // Copy extra data out of existing player.
        CraftPlayer oldPlayer = nmsPlayer.getBukkitEntity();
        ValueOutput output = createValueOutput(scopedCollector, nmsPlayer, extraData);
        oldPlayer.setExtraData(output);

        MinecraftServer server = nmsPlayer.level().getServer();
        injectPlayer(server, nmsPlayer);
        CraftPlayer newPlayer = nmsPlayer.getBukkitEntity();

        // Set extra data in new player.
        ValueInput input = createValueInput(scopedCollector, nmsPlayer, extraData);
        newPlayer.readExtraData(input);
        // The persistent data container belongs to the Bukkit wrapper, not the ServerPlayer.
        // Without copying it, saving drops all plugin data from the player file
        newPlayer.getPersistentDataContainer().putAll(oldPlayer.getPersistentDataContainer().toTagCompound());

        return newPlayer;
      }
    } catch (IllegalAccessException e) {
      logger.log(
          java.util.logging.Level.WARNING,
          e,
          () -> "Unable to inject ServerPlayer, certain player data may be lost when saving!"
      );
      return player;
    }
  }

  @Override
  public @Nullable InventoryView openInventory(
      Player bukkitPlayer,
      ISpecialInventory inventory,
      boolean viewOnly
  ) {
    ServerPlayer player = getHandle(bukkitPlayer);

    if (!OpenPlayer.isConnected(player.connection)) {
      return null;
    }

    // See net.minecraft.server.level.ServerPlayer#openMenu(MenuProvider)
    OpenChestMenu<?> menu;
    Component title;
    if (inventory instanceof BaseOpenInventory playerInv) {
      menu = playerInv.createMenu(player, player.nextContainerCounter(), viewOnly);
      title = playerInv.getTitle(player, menu);
    } else if (inventory instanceof OpenEnderChest enderChest) {
      menu = enderChest.createMenu(factory, player, player.nextContainerCounter(), viewOnly);
      title = enderChest.getTitle(menu);
    } else {
      return null;
    }

    // Should never happen, player is a ServerPlayer with an active connection.
    if (menu == null) {
      return null;
    }

    // Set up title. Title can only be set once for a menu, and is set during the open process.
    // Further title changes are a hack where the client is sent a "new" inventory with the same ID,
    // resulting in a title change but no other state modifications (like cursor position).
    menu.setTitle(title);

    var pair = CraftEventFactory.callInventoryOpenEventWithTitle(player, menu);
    AbstractContainerMenu opened = pair.getSecond();

    // Menu is null if event is cancelled.
    if (opened == null) {
      return null;
    }

    var newTitle = pair.getFirst();
    if (newTitle != null) {
      title = PaperAdventure.asVanilla(newTitle);
    }

    player.containerMenu = opened;
    player.connection.send(new ClientboundOpenScreenPacket(opened.containerId, opened.getType(), title));
    player.initMenu(opened);

    return opened.getBukkitView();
  }

}
