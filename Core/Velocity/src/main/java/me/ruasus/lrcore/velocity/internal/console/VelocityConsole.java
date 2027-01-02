package me.ruasus.lrcore.velocity.internal.console;

import com.velocitypowered.api.command.CommandSource;

import net.kyori.adventure.text.Component;

import me.ruasus.lrcore.common.internal.global.model.PureConsole;

public final class VelocityConsole extends PureConsole<CommandSource> {
  public VelocityConsole(final CommandSource console) {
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
    getSession().sendMessage(message);
  }
}
