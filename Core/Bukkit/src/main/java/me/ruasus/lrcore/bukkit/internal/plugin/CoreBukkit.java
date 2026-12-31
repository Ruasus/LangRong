package me.ruasus.lrcore.bukkit.internal.plugin;

import org.bukkit.Bukkit;

import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.bukkit.internal.event.BukkitEventBus;
import me.ruasus.lrcore.bukkit.internal.listener.BukkitListener;
import me.ruasus.lrcore.bukkit.internal.model.BukkitPlayer;
import me.ruasus.lrcore.bukkit.internal.model.BukkitServer;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
import me.ruasus.lrcore.common.internal.backend.plugin.AbsCore;
import me.ruasus.lrcore.common.internal.global.storage.ServerSchema;

public class CoreBukkit extends AbsCore<BukkitBootstrap> {
  public CoreBukkit(final BukkitBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected void setupManagers() {
    final String id = getConfigDispatcher().getManager(YAMLConfigManager.class).getString("config", "id", "bukkit");
    final BukkitServer server = new BukkitServer(id);
    getServerManager().putServer(server.getId(), server);
    Bukkit.getOnlinePlayers().forEach(player -> getPlayerManager().putPlayer(player.getUniqueId(), new BukkitPlayer(this, player)));
    final String serverId = server.getId();
    final int maxPlayers = server.getMaxPlayers();
    getBootstrap().getScheduler().executeAsync(
      () -> getStorage().ifPresent(storage -> storage.register(ServerSchema.INSTANCE).upsert(new ServerSchema.Value(serverId, maxPlayers))));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPostEnable() {
    super.onPostEnable();
    Bukkit.getPluginManager().registerEvents(new BukkitListener(this), getBootstrap());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected PureEventBus<?> provideEventBus() {
    return new BukkitEventBus(this);
  }
}
