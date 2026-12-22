package me.ruasus.lrcore.common.external.plugin;

import java.util.ArrayList;
import java.util.List;

import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.config.FileAccessException;
import me.ruasus.lrcore.common.external.plugin.config.FileDispatcher;

/**
 * Provides the shared plugin implementation and lifecycle hooks for all platforms.
 *
 * @param <B> the platform bootstrap type
 */
public abstract class PureLRPlugin<B extends LRPluginBootstrap> implements LRPlugin {
  private final B bootstrap;
  private volatile FileDispatcher fileDispatcher;

  /**
   * Creates a plugin bound to the supplied platform bootstrap.
   *
   * @param bootstrap the platform bootstrap
   */
  protected PureLRPlugin(B bootstrap) {
    this.bootstrap = bootstrap;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final B getBootstrap() {
    return bootstrap;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getAuthor() {
    return "Ruasus";
  }

  /**
   * {@inheritDoc}
   */
  public List<String> provideResources() {
    return new ArrayList<>(List.of("message.yml"));
  }

  /**
   * Gets the file dispatcher.
   *
   * @return the file dispatcher, or {@code null} if the plugin has not been loaded
   */
  public final FileDispatcher getFileDispatcher() {
    return fileDispatcher;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final void load() {
    try {
      fileDispatcher = new FileDispatcher(this);
    } catch (FileAccessException e) {
      throw new IllegalStateException("Failed to initialize file dispatcher", e);
    }
    onPreLoad();
    onPostLoad();
  }

  /**
   * Called immediately before the plugin's post-load hook.
   */
  public void onPreLoad() {}

  /**
   * Called after the plugin's pre-load hook.
   */
  public void onPostLoad() {}

  /**
   * {@inheritDoc}
   */
  @Override
  public final void enable() {
    onPreEnable();
    onPostEnable();
  }

  /**
   * Called immediately before the plugin's post-enable hook.
   */
  public void onPreEnable() {}

  /**
   * Called after the plugin's pre-enable hook.
   */
  public void onPostEnable() {}

  /**
   * {@inheritDoc}
   */
  @Override
  public final void disable() {
    onPreDisable();
    onPostDisable();
  }

  /**
   * Called immediately before the plugin's post-disable hook.
   */
  public void onPreDisable() {}

  /**
   * Called after the plugin's pre-disable hook.
   */
  public void onPostDisable() {}
}