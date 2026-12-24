package me.ruasus.lrcore.bukkit.internal.plugin;

import org.bukkit.Bukkit;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.bukkit.internal.event.BukkitEventBus;
import me.ruasus.lrcore.bukkit.internal.model.BukkitServer;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.external.plugin.config.YAMLConfigManager;
import me.ruasus.lrcore.common.internal.backend.plugin.AbsCore;

public final class CoreBukkit extends AbsCore<BukkitBootstrap> {
  public CoreBukkit(final BukkitBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPostEnable() {
    super.onPostEnable();
    LRServer server = new BukkitServer(getFileDispatcher().getManager(YAMLConfigManager.class).get("config", "id", String.class, "bukkit"));
    getServerManager().putServer(server.getId(), server);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected PureEventBus<?> provideEventBus() {
    return new BukkitEventBus(this);
  }
}
