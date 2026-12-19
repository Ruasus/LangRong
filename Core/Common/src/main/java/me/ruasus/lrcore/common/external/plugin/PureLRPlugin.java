package me.ruasus.lrcore.common.external.plugin;

import java.util.Map;
import java.util.Set;

import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

/**
 * Provides the shared plugin implementation and lifecycle hooks for all platforms.
 *
 * @param <B> the platform bootstrap type
 */
public abstract class PureLRPlugin<B extends LRPluginBootstrap> implements LRPlugin {
  private final B bootstrap;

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
   * Provides bundled resource names to load for this plugin.
   *
   * @return resource names, or {@code null} if none are provided
   */
  @Override
  public String[] provideResources() {
    return null;
  }

  /**
   * Provides paths whose missing keys must not be copied from bundled defaults.
   * File names are relative to the plugin data directory and omit their extensions.
   * Key paths use {@code .} as the separator.
   *
   * @return dynamic key paths grouped by file name, or {@code null} if none are provided
   */
  @Override
  public Map<String, Set<String>> provideDynamicKeys() {
    return null;
  }

  /**
   * Runs the plugin load lifecycle hooks in order.
   */
  @Override
  public final void load() {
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
   * Runs the plugin enable lifecycle hooks in order.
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
   * Runs the plugin disable lifecycle hooks in order.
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