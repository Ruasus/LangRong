package me.ruasus.lrcore.common.internal.global.hook.luckperms;

import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;

import me.ruasus.lrcore.api.event.EventSubscription;
import me.ruasus.lrcore.api.event.player.LRPlayerGetPrefixEvent;
import me.ruasus.lrcore.api.event.player.LRPlayerGetSuffixEvent;
import me.ruasus.lrcore.common.internal.global.hook.Hook;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

/**
 * Integrates LuckPerms with LangRong.
 */
public final class LuckPermsHook implements Hook {
  private final PureCore<?> plugin;
  private EventSubscription<LRPlayerGetPrefixEvent> prefixSubscription;
  private EventSubscription<LRPlayerGetSuffixEvent> suffixSubscription;

  public LuckPermsHook(PureCore<?> plugin) {
    this.plugin = plugin;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getId() {
    return "LuckPerms";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean isAvailable() {
    try {
      LuckPermsProvider.get();
      return true;
    } catch (IllegalStateException | NoClassDefFoundError e) {
      return false;
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void enable() {
    prefixSubscription = plugin.getEventBus().subscribe(plugin.getBootstrap(), LRPlayerGetPrefixEvent.class, this::onPlayerGetPrefix);
    suffixSubscription = plugin.getEventBus().subscribe(plugin.getBootstrap(), LRPlayerGetSuffixEvent.class, this::onPlayerGetSuffix);
  }

  private void onPlayerGetPrefix(LRPlayerGetPrefixEvent event) {
    User user = LuckPermsProvider.get().getUserManager().getUser(event.getPlayer().getUUID());
    if (user != null && user.getCachedData().getMetaData().getPrefix() != null)
      event.value(user.getCachedData().getMetaData().getPrefix());
  }

  private void onPlayerGetSuffix(LRPlayerGetSuffixEvent event) {
    User user = LuckPermsProvider.get().getUserManager().getUser(event.getPlayer().getUUID());
    if (user != null && user.getCachedData().getMetaData().getSuffix() != null)
      event.value(user.getCachedData().getMetaData().getSuffix());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void disable() {
    if (prefixSubscription != null)
      prefixSubscription.close();
    if (suffixSubscription != null)
      suffixSubscription.close();
  }
}