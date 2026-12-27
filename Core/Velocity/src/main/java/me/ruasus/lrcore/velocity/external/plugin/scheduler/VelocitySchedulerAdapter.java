package me.ruasus.lrcore.velocity.external.plugin.scheduler;

import java.util.concurrent.Executor;

import com.velocitypowered.api.proxy.ProxyServer;

import me.ruasus.lrcore.common.external.plugin.scheduler.SchedulerAdapter;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;

public final class VelocitySchedulerAdapter implements SchedulerAdapter {
  private final Executor async;

  public VelocitySchedulerAdapter(final VelocityBootstrap bootstrap) {
    async = task -> bootstrap.getProxy().getScheduler().buildTask(bootstrap, task).schedule();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Executor async() {
    return async;
  }
}
