package me.ruasus.lrcore.common.external.plugin.scheduler;

import java.util.concurrent.Executor;

public interface SchedulerAdapter {
  Executor async();

  default void executeAsync(final Runnable task) {
    async().execute(task);
  }
}
