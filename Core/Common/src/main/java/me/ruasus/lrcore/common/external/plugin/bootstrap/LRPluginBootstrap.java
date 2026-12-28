package me.ruasus.lrcore.common.external.plugin.bootstrap;

import java.io.InputStream;
import java.nio.file.Path;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.common.external.command.Sender;
import me.ruasus.lrcore.common.external.plugin.logging.PluginLogger;
import me.ruasus.lrcore.common.external.plugin.scheduler.SchedulerAdapter;

/**
 * Provides platform-specific services and information to an LRPlugin.
 */
public interface LRPluginBootstrap {
  /**
   * Gets the platform type.
   *
   * @return the platform type
   */
  Platform.Type getType();

  /**
   * Gets the platform version.
   *
   * @return the platform version
   */
  String getVersion();

  /**
   * Checks whether a plugin is enabled on the platform.
   *
   * @param id the plugin identifier
   * @return {@code true} if the plugin is enabled
   */
  boolean isPluginEnabled(String id);

  /**
   * Gets the directory used to store this plugin's data.
   *
   * @return the plugin data directory
   */
  Path getDataDirectory();

  /**
   * Gets the logger associated with this plugin.
   *
   * @return the plugin logger
   */
  PluginLogger getPluginLogger();

  /**
   * Gets the platform console sender.
   *
   * @return the console sender
   */
  Sender getConsole();

  /**
   * Registers a platform-native event listener for this plugin.
   *
   * @param listener the platform-native listener instance
   */
  void registerListener(Object listener);

  /**
   * Gets the platform scheduler adapter.
   *
   * @return the scheduler adapter
   */
  SchedulerAdapter getScheduler();

  /**
   * Opens a bundled resource as an input stream.
   *
   * @param name the resource name
   * @return the resource stream, or null if the resource cannot be found
   */
  InputStream getResourceStream(String name);
}
