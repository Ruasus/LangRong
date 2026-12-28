package me.ruasus.lrcore.bukkit.external.plugin.bootstrap;

import java.io.InputStream;
import java.nio.file.Path;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.bukkit.external.plugin.scheduler.BukkitSchedulerAdapter;
import me.ruasus.lrcore.bukkit.internal.model.BukkitConsole;
import me.ruasus.lrcore.common.external.command.Sender;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginLoader;
import me.ruasus.lrcore.common.external.plugin.logging.JavaLogger;
import me.ruasus.lrcore.common.external.plugin.logging.PluginLogger;
import me.ruasus.lrcore.common.external.plugin.scheduler.SchedulerAdapter;

/**
 * Provides the Bukkit platform bootstrap.
 */
public class BukkitBootstrap extends JavaPlugin implements LRPluginBootstrap {
  protected LRPlugin plugin;
  private PluginLogger logger;
  private final SchedulerAdapter scheduler = new BukkitSchedulerAdapter(this);

  /**
   * {@inheritDoc}
   */
  @Override
  public Platform.Type getType() {
    return Platform.Type.BUKKIT;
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
    return Bukkit.getPluginManager().isPluginEnabled(id);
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
    return new Sender(plugin, new BukkitConsole(this));
  }

  /**
   * Sends a component through the Bukkit command sender.
   *
   * @param sender the platform sender
   * @param message the component
   */
  public void sendMessage(final CommandSender sender, final Component message) {
    // TODO Later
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
    return getResource(name);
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
