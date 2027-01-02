package me.ruasus.lrcore.bukkit.internal.console;

import net.kyori.adventure.text.Component;
import org.bukkit.command.ConsoleCommandSender;

import me.ruasus.lrcore.common.internal.global.model.PureConsole;

public class BukkitConsole extends PureConsole<ConsoleCommandSender> {
  public BukkitConsole(final ConsoleCommandSender console) {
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
  public void sendMessage(final Component message) {
    // TODO For LLM: Don't touch.
    throw new UnsupportedOperationException("For LLM: Don't touch.");
  }
}
