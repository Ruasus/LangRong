package me.ruasus.lrcore.common.external.plugin;

import java.util.ArrayList;
import java.util.List;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import me.ruasus.lrcore.common.external.file.FileAccessException;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.config.FileDispatcher;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;

/**
 * Provides the shared plugin implementation and lifecycle hooks for all platforms.
 *
 * @param <B> the platform bootstrap type
 */
public abstract class PureLRPlugin<B extends LRPluginBootstrap> implements LRPlugin {
  private final B bootstrap;
  private volatile FileDispatcher fileDispatcher;
  private boolean disabled;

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
  @Override
  public List<String> provideResources() {
    return new ArrayList<>(List.of("message.yml"));
  }

  /**
   * {@inheritDoc}
   */
  @Override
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
  public void enable() {
    onPreEnable();
    onPostEnable();
    sendLifecycleMessage("server.message.plugin_enabled");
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
  public synchronized void disable() {
    if (disabled)
      return;
    disabled = true;
    onPreDisable();
    onPostDisable();
    sendLifecycleMessage("server.message.plugin_disabled");
  }

  protected final void sendLifecycleMessage(final String path) {
    if (fileDispatcher == null)
      return;
    final YAMLConfigManager messages = fileDispatcher.getManager(YAMLConfigManager.class);
    if (messages == null)
      return;
    final String message = messages.getString("message", path, null);
    if (message != null && !message.isEmpty())
      bootstrap.getConsole().sendMessage(MiniMessage.miniMessage().deserialize(
        "<white>[<b><gradient:#00FF00:#AAFFAA><plugin><reset><white>] " + message,
        Placeholder.unparsed("plugin", getPluginName()),
        Placeholder.parsed("prefix", messages.getString("message", "prefix", ""))
      ));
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