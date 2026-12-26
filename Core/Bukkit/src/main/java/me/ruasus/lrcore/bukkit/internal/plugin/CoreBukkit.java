package me.ruasus.lrcore.bukkit.internal.plugin;

import org.bukkit.Bukkit;

import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.bukkit.internal.event.BukkitEventBus;
import me.ruasus.lrcore.bukkit.internal.model.BukkitPlayer;
import me.ruasus.lrcore.bukkit.internal.model.BukkitServer;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.external.storage.Storage;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
import me.ruasus.lrcore.common.internal.backend.plugin.AbsCore;
import me.ruasus.lrcore.common.internal.global.storage.ServerSchema;

public final class CoreBukkit extends AbsCore<BukkitBootstrap> {
  public CoreBukkit(final BukkitBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected void setupManagers() {
    final String id = getFileDispatcher().getManager(YAMLConfigManager.class).getString("config", "id", "bukkit");
    final BukkitServer server = new BukkitServer(id);
    getServerManager().putServer(id, server);
    Bukkit.getOnlinePlayers().forEach(player -> getPlayerManager().putPlayer(player.getUniqueId(), new BukkitPlayer(this, player)));
    final ServerSchema.Value value = new ServerSchema.Value(server.getId(), server.getDisplay(), server.getMaxPlayers());
    getStorage().ifPresent(storage -> getBootstrap().getServer().getScheduler().runTaskAsynchronously(getBootstrap(), () ->
      storage.register(ServerSchema.INSTANCE).upsert(value)));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected PureEventBus<?> provideEventBus() {
    return new BukkitEventBus(this);
  }
}
