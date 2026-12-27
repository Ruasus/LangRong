package me.ruasus.lrcore.common.external.plugin;

import java.util.List;
import java.util.Optional;

import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.config.ConfigReloadListener;
import me.ruasus.lrcore.common.external.storage.PluginStorage;
import me.ruasus.lrcore.common.external.storage.Storage;

public abstract class PureStoragePlugin<B extends LRPluginBootstrap> extends PureLRPlugin<B> implements ConfigReloadListener {
  private final PluginStorage storage = new PluginStorage();

  protected PureStoragePlugin(final B bootstrap) {
    super(bootstrap);
  }

  /**
   * Gets this plugin's storage.
   *
   * @return the plugin storage, or empty if no provider is registered for its configured method
   */
  public final Optional<Storage> getStorage() {
    return storage.getStorage(this);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final void enable() {
    onPreEnable();
    storage.enable(this);
    onPostEnable();
    sendLifecycleMessage("server.message.plugin_enabled");
  }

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
      storage.disable(this);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final void onConfigReload(final List<String> names) {
    storage.onConfigReload(this, names);
  }
}
