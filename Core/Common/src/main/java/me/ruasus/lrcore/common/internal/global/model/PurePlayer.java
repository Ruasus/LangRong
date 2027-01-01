package me.ruasus.lrcore.common.internal.global.model;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.event.player.LRPlayerGetPrefixEvent;
import me.ruasus.lrcore.api.event.player.LRPlayerGetSuffixEvent;
import me.ruasus.lrcore.api.model.LRPlayer;
import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.external.event.EventPublisher;
import me.ruasus.lrcore.common.internal.global.event.player.ImplLRPlayerGetPrefixEvent;
import me.ruasus.lrcore.common.internal.global.event.player.ImplLRPlayerGetSuffixEvent;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

public abstract class PurePlayer<S> implements LRPlayer {
  private final S session;
  private volatile String previousServerId;

  public PurePlayer(S session) {
    this.session = session;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final LRServer getPreviousServer() {
    final String id = previousServerId;
    if (id == null)
      return null;
    return ((PureCore<?>) LRProvider.get()).getServerManager().getServer(id);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getPrefix() {
    final EventPublisher publisher = ((PureCore<?>) LRProvider.get()).getEventBus();
    if (!publisher.shouldPost(LRPlayerGetPrefixEvent.class))
      return "";
    ImplLRPlayerGetPrefixEvent event = new ImplLRPlayerGetPrefixEvent(this);
    publisher.post(event);
    return event.value();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getSuffix() {
    final EventPublisher publisher = ((PureCore<?>) LRProvider.get()).getEventBus();
    if (!publisher.shouldPost(LRPlayerGetSuffixEvent.class))
      return "";
    ImplLRPlayerGetSuffixEvent event = new ImplLRPlayerGetSuffixEvent(this);
    publisher.post(event);
    return event.value();
  }

  public final S getSession() {
    return session;
  }

  public final void setPreviousServerId(String value) {
    this.previousServerId = value;
  }
}
