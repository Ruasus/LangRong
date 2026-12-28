package me.ruasus.lrcore.velocity.external.plugin.bootstrap;

import java.io.InputStream;
import java.nio.file.Path;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.common.external.command.Sender;
import me.ruasus.lrcore.common.external.format.StringFormat;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginLoader;
import me.ruasus.lrcore.common.external.plugin.logging.PluginLogger;
import me.ruasus.lrcore.common.external.plugin.logging.Slf4jLogger;
import me.ruasus.lrcore.common.external.plugin.scheduler.SchedulerAdapter;
import me.ruasus.lrcore.velocity.external.plugin.scheduler.VelocitySchedulerAdapter;
import me.ruasus.lrcore.velocity.internal.model.VelocityConsole;

/**
 * Provides the Velocity platform bootstrap.
 */
public final class VelocityBootstrap implements LRPluginBootstrap {
  private LRPlugin plugin;
  private final PluginLogger logger;
  private final SchedulerAdapter scheduler;

  @Inject
  @DataDirectory
  private Path dataDirectory;

  @Inject
  private ProxyServer proxy;

  @Inject
  private PluginContainer container;

  @Inject
  public VelocityBootstrap(Logger logger) {
    this.logger = new Slf4jLogger(logger);
    scheduler = new VelocitySchedulerAdapter(this);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Platform.Type getType() {
    return Platform.Type.VELOCITY;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getVersion() {
    return container.getDescription().getVersion().orElse("unknown");
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean isPluginEnabled(String id) {
    return proxy.getPluginManager().isLoaded(StringFormat.lower(id));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Path getDataDirectory() {
    return dataDirectory;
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
    return new Sender(plugin, new VelocityConsole(proxy));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public InputStream getResourceStream(String name) {
    return getClass().getClassLoader().getResourceAsStream(name);
  }

  /**
   * Gets the Velocity proxy.
   *
   * @return the Velocity proxy
   */
  public ProxyServer getProxy() {
    return proxy;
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
  @Subscribe
  public void onProxyInitialize(ProxyInitializeEvent event) {
    plugin = LRPluginLoader.load(this);
    plugin.load();
    plugin.enable();
  }

  /**
   * {@inheritDoc}
   */
  @Subscribe
  public void onProxyShutdown(ProxyShutdownEvent event) {
    if (plugin != null)
      plugin.disable();
  }
}
