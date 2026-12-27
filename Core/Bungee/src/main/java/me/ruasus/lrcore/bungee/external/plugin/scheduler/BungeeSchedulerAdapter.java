package me.ruasus.lrcore.bungee.external.plugin.scheduler;

import java.util.concurrent.Executor;

import me.ruasus.lrcore.bungee.external.plugin.bootstrap.BungeeBootstrap;
import me.ruasus.lrcore.common.external.plugin.scheduler.SchedulerAdapter;

public final class BungeeSchedulerAdapter implements SchedulerAdapter {
  private final Executor async;

  public BungeeSchedulerAdapter(final BungeeBootstrap bootstrap) {
    async = task -> bootstrap.getProxy().getScheduler().runAsync(bootstrap, task);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Executor async() {
    return async;
  }
}
