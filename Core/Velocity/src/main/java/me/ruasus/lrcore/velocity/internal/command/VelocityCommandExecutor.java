package me.ruasus.lrcore.velocity.internal.command;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;

import me.ruasus.lrcore.common.external.command.CommandDispatcher;
import me.ruasus.lrcore.velocity.internal.console.VelocityConsole;
import me.ruasus.lrcore.velocity.internal.model.VelocityPlayer;

public final class VelocityCommandExecutor implements SimpleCommand {
  private final String rootName;
  private final CommandDispatcher dispatcher;

  public VelocityCommandExecutor(final String rootName, final CommandDispatcher dispatcher) {
    this.rootName = rootName;
    this.dispatcher = dispatcher;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void execute(final Invocation invocation) {
    if (invocation.source() instanceof Player player)
      dispatcher.execute(new VelocityPlayer(player), rootName, invocation.arguments());
    else
      dispatcher.execute(new VelocityConsole(invocation.source()), rootName, invocation.arguments());
  }
}