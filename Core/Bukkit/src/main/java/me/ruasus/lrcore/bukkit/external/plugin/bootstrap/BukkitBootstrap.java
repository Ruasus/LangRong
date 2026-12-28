package me.ruasus.lrcore.bukkit.external.plugin.bootstrap;

import java.io.InputStream;
import java.nio.file.Path;

import org.bukkit.Bukkit;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.bukkit.external.plugin.scheduler.BukkitSchedulerAdapter;
import me.ruasus.lrcore.bukkit.internal.command.BukkitSender;
import me.ruasus.lrcore.common.external.command.Sender;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginLoader;
import me.ruasus.lrcore.common.external.plugin.logging.JavaLogger;
import me.ruasus.lrcore.common.external.plugin.logging.PluginLogger;
import me.ruasus.lrcore.common.external.plugin.scheduler.SchedulerAdapter;

public class BukkitBootstrap extends JavaPlugin implements LRPluginBootstrap, Listener {
  protected LRPlugin plugin;
  private PluginLogger logger;
  private final SchedulerAdapter scheduler = new BukkitSchedulerAdapter(this);

  @Override
  public Platform.Type getType() {
    return Platform.Type.BUKKIT;
  }

  @Override
  public String getVersion() {
    return getDescription().getVersion();
  }

  @Override
  public boolean isPluginEnabled(String id) {
    return Bukkit.getPluginManager().isPluginEnabled(id);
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
    return new BukkitSender(Bukkit.getConsoleSender(), plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void registerListener() {
    Bukkit.getPluginManager().registerEvents(this, this);
  }

  @Override
  public void unregisterListener() {
    HandlerList.unregisterAll(this);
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
