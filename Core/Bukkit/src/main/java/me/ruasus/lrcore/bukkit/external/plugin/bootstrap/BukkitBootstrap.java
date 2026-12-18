package me.ruasus.lrcore.bukkit.external.plugin.bootstrap;

import java.io.InputStream;
import java.nio.file.Path;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginLoader;
import me.ruasus.lrcore.common.external.plugin.logging.JavaLogger;
import me.ruasus.lrcore.common.external.plugin.logging.PluginLogger;

public class BukkitBootstrap extends JavaPlugin implements LRPluginBootstrap {
  private PureLRPlugin<BukkitBootstrap> plugin;
  private PluginLogger logger;

  @Override
  public Platform.Type getType() {
    return Platform.Type.BUKKIT;
  }

  @Override
  public String getVersion() {
    return getDescription().getVersion();
  }

  @Override
  public boolean isPluginEnabled(String pluginId) {
    return Bukkit.getPluginManager().isPluginEnabled(pluginId);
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
    return getResource(name);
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