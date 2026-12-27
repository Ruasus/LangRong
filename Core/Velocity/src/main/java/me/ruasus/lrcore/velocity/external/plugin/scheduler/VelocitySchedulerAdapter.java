package me.ruasus.lrcore.velocity.external.plugin.scheduler;

import java.util.concurrent.Executor;

import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.ProxyServer;

import me.ruasus.lrcore.common.external.plugin.scheduler.SchedulerAdapter;

public final class VelocitySchedulerAdapter implements SchedulerAdapter {
  private final Executor async;

  public VelocitySchedulerAdapter(final ProxyServer proxy, final PluginContainer container) {
    async = task -> proxy.getScheduler().buildTask(container, task).schedule();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Executor async() {
    return async;
  }
}
