package me.ruasus.lrcore.bukkit.internal.console;

import net.md_5.bungee.chat.ComponentSerializer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.bukkit.command.ConsoleCommandSender;

import me.ruasus.lrcore.api.model.LRConsole;

public final class BukkitConsole implements LRConsole {
  private final ConsoleCommandSender console;

  public BukkitConsole(final ConsoleCommandSender console) {
    this.console = console;
  }

  /**

   * {@inheritDoc}

   */
  @Override
  public final boolean hasPermission(final String permission) {
    return console.hasPermission(permission);
  }

  /**

   * {@inheritDoc}

   */
  @Override
  public final void sendMessage(final Component message) {
    console.spigot().sendMessage(ComponentSerializer.parse(GsonComponentSerializer.gson().serialize(message)));
  }
}
