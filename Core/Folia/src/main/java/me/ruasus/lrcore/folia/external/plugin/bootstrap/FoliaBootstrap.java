package me.ruasus.lrcore.folia.external.plugin.bootstrap;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.common.external.plugin.scheduler.SchedulerAdapter;
import me.ruasus.lrcore.folia.external.plugin.scheduler.FoliaSchedulerAdapter;
import me.ruasus.lrcore.paper.external.plugin.bootstrap.PaperBootstrap;

public final class FoliaBootstrap extends PaperBootstrap {
  private final SchedulerAdapter scheduler = new FoliaSchedulerAdapter(this);

  /**
   * {@inheritDoc}
   */
  @Override
  public Platform.Type getType() {
    return Platform.Type.FOLIA;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public SchedulerAdapter getScheduler() {
    return scheduler;
  }
}
