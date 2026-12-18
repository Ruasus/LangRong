package me.ruasus.lrcore.bungee.external.plugin.bootstrap;

import java.io.InputStream;
import java.nio.file.Path;

import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.plugin.Plugin;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginLoader;
import me.ruasus.lrcore.common.external.plugin.logging.JavaLogger;
import me.ruasus.lrcore.common.external.plugin.logging.PluginLogger;

public final class BungeeBootstrap extends Plugin implements LRPluginBootstrap {
  private PureLRPlugin<BungeeBootstrap> plugin;
  private PluginLogger logger;

  @Override
  public Platform.Type getType() {
    return Platform.Type.BUNGEE;
  }

  @Override
  public String getVersion() {
    return getDescription().getVersion();
  }

  @Override
  public boolean isPluginEnabled(String pluginId) {
    return ProxyServer.getInstance().getPluginManager().getPlugin(pluginId) != null;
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