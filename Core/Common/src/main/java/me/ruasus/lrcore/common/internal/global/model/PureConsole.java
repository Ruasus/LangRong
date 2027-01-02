package me.ruasus.lrcore.common.internal.global.model;

import me.ruasus.lrcore.api.model.LRConsole;

public abstract class PureConsole<S> implements LRConsole {
  private final S session;

  public PureConsole(S session) {
    this.session = session;
  }

  public final S getSession() {
    return session;
  }
}
