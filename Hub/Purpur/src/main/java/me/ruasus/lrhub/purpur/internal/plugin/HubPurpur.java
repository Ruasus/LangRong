package me.ruasus.lrhub.purpur.internal.plugin.HubPurpur;

import java.util.List;

import me.ruasus.lrhub.common.internal.backend.plugin.AbsHub;
import me.ruasus.lrcore.purpur.external.plugin.bootstrap.PurpurBootstrap;
import me.ruasus.lrcore.common.external.format.StringFormat;

public final class HubPurpur extends AbsHub<PurpurBootstrap> {
  public HubPurpur(final PurpurBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<String> provideResources() {
    return StringFormat.concat(super.provideResources(), "config.yml");
  }
}
