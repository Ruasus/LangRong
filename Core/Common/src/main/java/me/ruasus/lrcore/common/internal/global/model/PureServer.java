package me.ruasus.lrcore.common.internal.global.model;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.external.format.StringFormat;

public abstract class PureServer implements LRServer {
  private String id;
  private String display;

  public PureServer(String id) {
    setId(id);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getId() {
    return id;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getDisplay() {
    return display != null ? display : id;
  }

  public final void setId(String id) {
    this.id = StringFormat.lower(id);
  }

  public final void setDisplay(String display) {
    this.display = display != null ? display + "<reset>" : null;
  }
}