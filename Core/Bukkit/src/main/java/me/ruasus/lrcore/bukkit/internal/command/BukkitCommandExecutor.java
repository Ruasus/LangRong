package me.ruasus.lrcore.bukkit.internal.command;

import java.util.Arrays;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import me.ruasus.lrcore.bukkit.internal.console.BukkitConsole;
import me.ruasus.lrcore.bukkit.internal.model.BukkitPlayer;
import me.ruasus.lrcore.common.external.command.CommandDispatcher;

public final class BukkitCommandExecutor implements CommandExecutor {
  private final CommandDispatcher dispatcher;

  public BukkitCommandExecutor(final CommandDispatcher dispatcher) {
    this.dispatcher = dispatcher;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean onCommand(final CommandSender sender, final Command command, final String label, final String[] args) {
    if (sender instanceof Player player)
      dispatcher.execute(new BukkitPlayer(player), command.getName(), Arrays.asList(args));
    else if (sender instanceof ConsoleCommandSender console)
      dispatcher.execute(new BukkitConsole(console), command.getName(), Arrays.asList(args));
    return true;
  }
}