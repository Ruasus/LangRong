package me.ruasus.lrcore.bungee.internal.command;

import net.md_5.bungee.api.CommandSender;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.plugin.Command;

import me.ruasus.lrcore.bungee.internal.console.BungeeConsole;
import me.ruasus.lrcore.bungee.internal.model.BungeePlayer;
import me.ruasus.lrcore.common.external.command.CommandDispatcher;

public final class BungeeCommandExecutor extends Command {
  private final CommandDispatcher dispatcher;

  public BungeeCommandExecutor(final String rootName, final CommandDispatcher dispatcher) {
    super(rootName);
    this.dispatcher = dispatcher;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void execute(final CommandSender sender, final String[] args) {
    if (sender instanceof ProxiedPlayer player)
      dispatcher.execute(new BungeePlayer(player), getName(), args);
    else
      dispatcher.execute(new BungeeConsole(sender), getName(), args);
  }
}