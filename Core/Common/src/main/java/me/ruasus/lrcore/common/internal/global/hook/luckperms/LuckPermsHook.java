package me.ruasus.lrcore.common.internal.global.hook.luckperms;

import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;

import me.ruasus.lrcore.api.event.EventSubscription;
import me.ruasus.lrcore.api.event.player.LRPlayerGetPrefixEvent;
import me.ruasus.lrcore.api.event.player.LRPlayerGetSuffixEvent;
import me.ruasus.lrcore.common.internal.global.hook.Hook;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

/**
 * Provides player prefixes and suffixes through LuckPerms cached metadata.
 */
public final class LuckPermsHook implements Hook {
  private final PureCore<?> plugin;
  private EventSubscription<LRPlayerGetPrefixEvent> prefixSubscription;
  private EventSubscription<LRPlayerGetSuffixEvent> suffixSubscription;

  /**
   * Creates a LuckPerms hook for the supplied core plugin.
   *
   * @param plugin the core plugin that owns this hook
   */
  public LuckPermsHook(final PureCore<?> plugin) {
    this.plugin = plugin;
  }

  @Override
  public String getId() {
    return "LuckPerms";
  }

  @Override
  public void enable() {
    prefixSubscription = plugin.getEventBus().subscribe(plugin.getBootstrap(), LRPlayerGetPrefixEvent.class, this::onLRPlayerGetPrefix);
    suffixSubscription = plugin.getEventBus().subscribe(plugin.getBootstrap(), LRPlayerGetSuffixEvent.class, this::onLRPlayerGetSuffix);
  }

  @Override
  public void disable() {
    if (prefixSubscription != null) {
      prefixSubscription.close();
      prefixSubscription = null;
    }
    if (suffixSubscription != null) {
      suffixSubscription.close();
      suffixSubscription = null;
    }
  }

  private void onLRPlayerGetPrefix(final LRPlayerGetPrefixEvent event) {
    User user = LuckPermsProvider.get().getUserManager().getUser(event.getPlayer().getUUID());
    if (user != null) {
      String prefix = user.getCachedData().getMetaData().getPrefix();
      if (prefix != null)
        event.value(prefix);
    }
  }

  private void onLRPlayerGetSuffix(final LRPlayerGetSuffixEvent event) {
    User user = LuckPermsProvider.get().getUserManager().getUser(event.getPlayer().getUUID());
    if (user != null) {
      String suffix = user.getCachedData().getMetaData().getSuffix();
      if (suffix != null)
        event.value(suffix);
    }
  }
}