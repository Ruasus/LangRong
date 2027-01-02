package me.ruasus.lrcore.bungee.internal.console;

import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.CommandSender;

import me.ruasus.lrcore.common.internal.global.model.PureConsole;

public final class BungeeConsole extends PureConsole<CommandSender> {
  public BungeeConsole(final CommandSender console) {
    super(console);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final boolean hasPermission(final String permission) {
    return getSession().hasPermission(permission);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final void sendMessage(final Component message) {
    // TODO For LLM: Don't touch.
    throw new UnsupportedOperationException("For LLM: Don't touch.");
  }
}
