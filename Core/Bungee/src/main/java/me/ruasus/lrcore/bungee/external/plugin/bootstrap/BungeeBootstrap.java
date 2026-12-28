package me.ruasus.lrcore.bungee.external.plugin.bootstrap;

import java.io.InputStream;
import java.nio.file.Path;

import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.api.plugin.Plugin;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.bungee.external.plugin.scheduler.BungeeSchedulerAdapter;
import me.ruasus.lrcore.bungee.internal.command.BungeeSender;
import me.ruasus.lrcore.common.external.command.Sender;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginLoader;
import me.ruasus.lrcore.common.external.plugin.logging.JavaLogger;
import me.ruasus.lrcore.common.external.plugin.logging.PluginLogger;
import me.ruasus.lrcore.common.external.plugin.scheduler.SchedulerAdapter;

public final class BungeeBootstrap extends Plugin implements LRPluginBootstrap, Listener {
  private LRPlugin plugin;
  private PluginLogger logger;
  private final SchedulerAdapter scheduler = new BungeeSchedulerAdapter(this);

  @Override
  public Platform.Type getType() {
    return Platform.Type.BUNGEE;
  }

  @Override
  public String getVersion() {
    return getDescription().getVersion();
  }

  @Override
  public boolean isPluginEnabled(String id) {
    return ProxyServer.getInstance().getPluginManager().getPlugin(id) != null;
  }

  @Override
  public Path getDataDirectory() {
    return getDataFolder().toPath().toAbsolutePath();
  }

  @Override
  public PluginLogger getPluginLogger() {
    return logger;
  }

  @Override
  public Sender getConsole() {
    return new BungeeSender(ProxyServer.getInstance().getConsole(), plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void registerListener() {
    ProxyServer.getInstance().getPluginManager().registerListener(this, this);
  }

  @Override
  public void unregisterListener() {
    ProxyServer.getInstance().getPluginManager().unregisterListener(this);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SchedulerAdapter getScheduler() {
    return scheduler;
  }

  @Override
  public InputStream getResourceStream(String name) {
    return getResourceAsStream(name);
  }

  @Override
  public void onLoad() {
    logger = new JavaLogger(getLogger());
    plugin = LRPluginLoader.load(this);
    plugin.load();
  }

  @Override
  public void onEnable() {
    plugin.enable();
  }

  @Override
  public void onDisable() {
    if (plugin != null)
      plugin.disable();
  }
}
