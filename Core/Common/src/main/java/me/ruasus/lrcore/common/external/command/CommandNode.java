package me.ruasus.lrcore.common.external.command;

import me.ruasus.lrcore.common.external.model.manager.MapManager;

public final class CommandNode extends MapManager<String, CommandNode> {
  private final String name;
  private final String permission;

  private CommandNode(final String name, final String permission) {
    this.name = name;
    this.permission = permission;
  }

  public static CommandNode named(final String name) {
    return named(name, null);
  }

  public static CommandNode named(final String name, final String permission) {
    return new CommandNode(name, permission);
  }

  public String name() {
    return name;
  }

  public String permission() {
    return permission;
  }

  public CommandNode then(final CommandNode child) {
    put(child.name, child);
    return this;
  }
}
