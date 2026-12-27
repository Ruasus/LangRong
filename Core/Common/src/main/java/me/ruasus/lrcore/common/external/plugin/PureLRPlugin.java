package me.ruasus.lrcore.common.external.plugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.common.external.file.FileAccessException;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.config.FileDispatcher;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
import me.ruasus.lrcore.common.external.storage.Method;
import me.ruasus.lrcore.common.external.storage.Storage;
import me.ruasus.lrcore.common.internal.global.api.PureAPIProvider;
import me.ruasus.lrcore.common.internal.global.storage.StorageHandle;
import me.ruasus.lrcore.common.internal.global.storage.StorageManager;

/**
 * Provides the shared plugin implementation and lifecycle hooks for all platforms.
 *
 * @param <B> the platform bootstrap type
 */
public abstract class PureLRPlugin<B extends LRPluginBootstrap> implements LRPlugin {
  private final B bootstrap;
  private volatile FileDispatcher fileDispatcher;
  private Storage storage;
  private StorageManager storageManager;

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
  public final synchronized Optional<Storage> getStorage() {
    if (storage != null)
      return Optional.of(storage);
    if (fileDispatcher != null) {
      final YAMLConfigManager config = fileDispatcher.getManager(YAMLConfigManager.class);
      if (config != null) {
        final String name = config.getString("config", "storage.method", null);
        if (name != null && !name.isBlank()) {
          final Method.Type method;
          try {
            method = Method.Type.valueOf(name.trim().toUpperCase(Locale.ROOT));
          } catch (final IllegalArgumentException exception) {
            throw new IllegalStateException("Unknown storage method: " + name, exception);
          }
          final StorageManager manager = storageManager == null ? provideStorageManager() : storageManager;
          final Optional<StorageHandle> handle = manager.open(this, method, config);
          if (handle.isPresent()) {
            storageManager = manager;
            storage = handle.get();
            return Optional.of(storage);
          }
        }
      }
    }
    return Optional.empty();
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

  protected StorageManager provideStorageManager() {
    return ((PureAPIProvider<?>) LRProvider.get()).getStorageManager();
  }

  /**
   * Schedules storage reconciliation away from the platform thread.
   */
  public final void reconcileStorage() {
    bootstrap.getScheduler().executeAsync(this::reconcileStorageAsync);
  }

  private synchronized void reconcileStorageAsync() {
    if (!bootstrap.isPluginEnabled(getPluginName()))
      return;
    final YAMLConfigManager config = fileDispatcher == null ? null : fileDispatcher.getManager(YAMLConfigManager.class);
    if (config != null) {
      final String name = config.getString("config", "storage.method", null);
      if (name != null && !name.isBlank()) {
        final Method.Type method;
        try {
          method = Method.Type.valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (final IllegalArgumentException exception) {
          throw new IllegalStateException("Unknown storage method: " + name, exception);
        }
        storageManager = storageManager == null ? provideStorageManager() : storageManager;
        storage = storageManager.reconcile(this, method, config).orElse(null);
        return;
      }
    }
    if (storageManager != null)
      storageManager.release(this);
    storage = null;
  }

  private synchronized void releaseStorage() {
    try {
      if (storageManager != null)
        storageManager.release(this);
    } finally {
      storageManager = null;
      storage = null;
    }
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
    getStorage();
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
  public final void disable() {
    try {
      onPreDisable();
      onPostDisable();
      sendLifecycleMessage("server.message.plugin_disabled");
    } finally {
      releaseStorage();
    }
  }

  private void sendLifecycleMessage(final String path) {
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