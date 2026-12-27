package me.ruasus.lrcore.bukkit.external.plugin.scheduler;

import java.util.concurrent.Executor;

import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.common.external.plugin.scheduler.SchedulerAdapter;

public final class BukkitSchedulerAdapter implements SchedulerAdapter {
  private final Executor async;

  public BukkitSchedulerAdapter(final BukkitBootstrap bootstrap) {
    async = task -> bootstrap.getServer().getScheduler().runTaskAsynchronously(bootstrap, task);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Executor async() {
    return async;
  }
}
