package me.ruasus.lrcore.common.external.plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import me.ruasus.lrcore.common.external.api.LRProvider;
import me.ruasus.lrcore.common.external.command.Sender;
import me.ruasus.lrcore.common.external.file.FileAccessException;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReloadListener;
import me.ruasus.lrcore.common.external.plugin.config.ConfigDispatcher;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
import me.ruasus.lrcore.common.external.storage.Storage;

/**
 * Provides the shared plugin implementation and lifecycle hooks for all platforms.
 *
 * @param <B> the platform bootstrap type
 */
public abstract class PureLRPlugin<B extends LRPluginBootstrap> implements LRPlugin, ConfigReloadListener {
  private final B bootstrap;
  private volatile ConfigDispatcher configDispatcher;
  private Storage storage;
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
    if (!bootstrap.isPluginEnabled(getPluginName()))
      return Optional.empty();
    if (storage != null)
      return Optional.of(storage);
    if (disabled)
      return Optional.empty();
    storage = LRProvider.get().getStorageManager().reconcile(this).orElse(null);
    return Optional.ofNullable(storage);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final void onConfigReload(final List<String> names) {
    if (names != null && !names.contains("config.yml"))
      return;
    bootstrap.getScheduler().executeAsync(() -> {
      synchronized (this) {
        if (!disabled)
          storage = LRProvider.get().getStorageManager().reconcile(this).orElse(null);
      }
    });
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
  public void enable() {
    onPreEnable();
    bootstrap.getScheduler().executeAsync(() -> {
      synchronized (this) {
        if (!disabled)
          storage = LRProvider.get().getStorageManager().reconcile(this).orElse(null);
      }
    });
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
    try {
      onPreDisable();
      onPostDisable();
      sendLifecycleMessage("server.message.plugin_disabled");
    } finally {
      if (storage != null) {
        LRProvider.get().getStorageManager().release(this);
        storage = null;
      }
    }
  }

  public final void sendMessage(final Sender sender, final String path, final TagResolver... tags) {
    if (configDispatcher == null)
      return;
    final YAMLConfigManager messages = configDispatcher.getManager(YAMLConfigManager.class);
    if (messages != null)
      sender.sendMessage(messages.getString("message", path, null), messages.getString("message", "prefix", null), tags);
  }

  public final void sendMessage(final String path, final TagResolver... tags) {
    if (configDispatcher == null)
      return;
    final YAMLConfigManager messages = configDispatcher.getManager(YAMLConfigManager.class);
    if (messages == null)
      return;
    final String message = messages.getString("message", path, null);
    if (message != null && !message.isEmpty())
      bootstrap.getConsole().sendMessage(
        "<white>[<b><gradient:#00FF00:#AAFFAA><plugin><reset><white>] " + message,
        messages.getString("message", "prefix", null),
        TagResolver.resolver(Placeholder.unparsed("plugin", getPluginName()), TagResolver.resolver(tags))
      );
  }

  protected final void sendLifecycleMessage(final String path) {
    if (configDispatcher == null)
      return;
    final YAMLConfigManager messages = configDispatcher.getManager(YAMLConfigManager.class);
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