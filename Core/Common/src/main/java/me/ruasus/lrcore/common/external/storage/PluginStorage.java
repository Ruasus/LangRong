package me.ruasus.lrcore.common.external.storage;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import me.ruasus.lrcore.common.external.api.LRProvider;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReader;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;

public final class PluginStorage {
  private PluginStorageManager manager;
  private Storage storage;
  private boolean enabled;

  public synchronized Optional<Storage> getStorage(final LRPlugin plugin) {
    if (!enabled || !plugin.getBootstrap().isPluginEnabled(plugin.getPluginName()))
      return Optional.empty();
    if (storage != null)
      return Optional.of(storage);
    final YAMLConfigManager config = getConfig(plugin);
    if (config == null)
      return Optional.empty();
    final Method.Type method = getMethod(config);
    if (method == null)
      return Optional.empty();
    final PluginStorageManager current = manager == null ? LRProvider.get().getStorageManager() : manager;
    final Optional<Storage> opened = current.open(plugin, method, config);
    if (opened.isPresent()) {
      manager = current;
      storage = opened.get();
    }
    return opened;
  }

  public synchronized void enable(final LRPlugin plugin) {
    enabled = true;
    plugin.getBootstrap().getScheduler().executeAsync(() -> {
      if (plugin.getBootstrap().isPluginEnabled(plugin.getPluginName()))
        getStorage(plugin);
    });
  }

  public void onConfigReload(final LRPlugin plugin, final List<String> names) {
    if (names != null && !names.contains("config.yml"))
      return;
    if (!plugin.getBootstrap().isPluginEnabled(plugin.getPluginName()))
      return;
    plugin.getBootstrap().getScheduler().executeAsync(() -> reconcile(plugin));
  }

  public synchronized void reconcile(final LRPlugin plugin) {
    if (!enabled || !plugin.getBootstrap().isPluginEnabled(plugin.getPluginName()))
      return;
    final YAMLConfigManager config = getConfig(plugin);
    final Method.Type method = config == null ? null : getMethod(config);
    if (method == null) {
      if (manager != null)
        manager.release(plugin);
      storage = null;
      return;
    }
    manager = manager == null ? LRProvider.get().getStorageManager() : manager;
    storage = manager.reconcile(plugin, method, config).orElse(null);
  }

  public synchronized void disable(final LRPlugin plugin) {
    enabled = false;
    try {
      if (manager != null)
        manager.release(plugin);
    } finally {
      manager = null;
      storage = null;
    }
  }

  private YAMLConfigManager getConfig(final LRPlugin plugin) {
    return plugin.getFileDispatcher() == null ? null : plugin.getFileDispatcher().getManager(YAMLConfigManager.class);
  }

  private Method.Type getMethod(final ConfigReader config) {
    final String name = config.getString("config", "storage.method", null);
    if (name == null || name.isBlank())
      return null;
    try {
      return Method.Type.valueOf(name.trim().toUpperCase(Locale.ROOT));
    } catch (final IllegalArgumentException exception) {
      throw new IllegalStateException("Unknown storage method: " + name, exception);
    }
  }
}
