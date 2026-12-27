package me.ruasus.lrcore.folia.external.plugin.scheduler;

import java.util.concurrent.Executor;

import me.ruasus.lrcore.common.external.plugin.scheduler.SchedulerAdapter;
import me.ruasus.lrcore.folia.external.plugin.bootstrap.FoliaBootstrap;

public final class FoliaSchedulerAdapter implements SchedulerAdapter {
  private final Executor async;

  public FoliaSchedulerAdapter(final FoliaBootstrap bootstrap) {
    async = task -> bootstrap.getServer().getAsyncScheduler().runNow(bootstrap, scheduledTask -> task.run());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Executor async() {
    return async;
  }
}
