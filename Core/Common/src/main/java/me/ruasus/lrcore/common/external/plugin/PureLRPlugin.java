package me.ruasus.lrcore.common.external.plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import me.ruasus.lrcore.common.external.api.LRProvider;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
import me.ruasus.lrcore.common.external.file.FileAccessException;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.config.ConfigDispatcher;
import me.ruasus.lrcore.common.external.storage.Storage;

/**
 * Provides the shared plugin implementation and lifecycle hooks for all platforms.
 *
 * @param <B> the platform bootstrap type
 */
public abstract class PureLRPlugin<B extends LRPluginBootstrap> implements LRPlugin {
  private final B bootstrap;
  private volatile ConfigDispatcher configDispatcher;
  private Storage storage;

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
  public ArrayList<String> provideResources() {
    return new ArrayList<>(List.of("message.yml"));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final ConfigDispatcher getConfigDispatcher() {
    return configDispatcher;
  }

  /**
   * Gets this plugin's storage.
   *
   * @return the plugin storage, or empty if no provider is registered for its configured method
   * @apiNote Call this method off the platform main thread.
   */
  public final synchronized Optional<Storage> getStorage() {
    if (storage != null)
      return Optional.of(storage);
    storage = LRProvider.get().getStorageManager().create(this).orElse(null);
    return Optional.ofNullable(storage);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final void load() {
    try {
      configDispatcher = new ConfigDispatcher(this);
    } catch (FileAccessException e) {
      throw new IllegalStateException("Failed to initialize config dispatcher", e);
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
    sendConsoleMessage("server.message.plugin_enabled");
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
    try {
      onPreDisable();
      onPostDisable();
      sendConsoleMessage("server.message.plugin_disabled");
    } finally {
      final Storage previous = storage;
      storage = null;
      if (previous != null)
        previous.close();
    }
  }

  private void sendConsoleMessage(final String path) {
    final YAMLConfigManager messages = configDispatcher.getManager(YAMLConfigManager.class);
    final String message = messages.getString("message", path, null);
    if (message == null || message.isEmpty())
      return;
    final String prefix = messages.getString("message", "prefix", null);
    bootstrap.getConsole().sendMessage(
      MiniMessage.miniMessage().deserialize("<white>[<b><gradient:#00FF00:#AAFFAA>" + getPluginName() + "<reset><white>] ")
        .append(MiniMessage.miniMessage().deserialize(message, TagResolver.resolver(
          Placeholder.unparsed("lr_player_name", "System"),
          prefix != null ? Placeholder.parsed("prefix", prefix) : TagResolver.empty()
        )))
    );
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
