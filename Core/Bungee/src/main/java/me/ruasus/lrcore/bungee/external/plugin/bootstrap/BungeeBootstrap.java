package me.ruasus.lrcore.bungee.external.plugin.bootstrap;

import java.io.InputStream;
import java.nio.file.Path;

import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.plugin.Plugin;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.bungee.external.plugin.scheduler.BungeeSchedulerAdapter;
import me.ruasus.lrcore.bungee.internal.model.BungeeConsole;
import me.ruasus.lrcore.common.external.command.Sender;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginLoader;
import me.ruasus.lrcore.common.external.plugin.logging.JavaLogger;
import me.ruasus.lrcore.common.external.plugin.logging.PluginLogger;
import me.ruasus.lrcore.common.external.plugin.scheduler.SchedulerAdapter;

/**
 * Provides the Bungee platform bootstrap.
 */
public final class BungeeBootstrap extends Plugin implements LRPluginBootstrap {
  private LRPlugin plugin;
  private PluginLogger logger;
  private final SchedulerAdapter scheduler = new BungeeSchedulerAdapter(this);

  /**
   * {@inheritDoc}
   */
  @Override
  public Platform.Type getType() {
    return Platform.Type.BUNGEE;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getVersion() {
    return getDescription().getVersion();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean isPluginEnabled(String id) {
    return ProxyServer.getInstance().getPluginManager().getPlugin(id) != null;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Path getDataDirectory() {
    return getDataFolder().toPath().toAbsolutePath();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public PluginLogger getPluginLogger() {
    return logger;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Sender getConsole() {
    return new Sender(plugin, new BungeeConsole());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SchedulerAdapter getScheduler() {
    return scheduler;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public InputStream getResourceStream(String name) {
    return getResourceAsStream(name);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onLoad() {
    logger = new JavaLogger(getLogger());
    plugin = LRPluginLoader.load(this);
    plugin.load();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onEnable() {
    plugin.enable();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onDisable() {
    if (plugin != null)
      plugin.disable();
  }
}
