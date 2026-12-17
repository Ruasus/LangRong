package me.ruasus.lrcore.common.internal.backend.model;

import me.ruasus.lrcore.common.internal.global.model.PurePlayer;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

public abstract class AbsPlayer<P extends PureCore<?>, S> extends PurePlayer<P, S> {
  public AbsPlayer(P plugin, S session) {
    super(plugin, session);
  }
}