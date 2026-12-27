package me.ruasus.lrcore.common.external.command;

import me.ruasus.lrcore.common.external.model.manager.MapManager;

public final class CommandNode extends MapManager<String, CommandNode> {
  private final String name;
  private String permission;

  private CommandNode(final String name) {
    this.name = name;
  }

  public static CommandNode literal(final String name) {
    return new CommandNode(name);
  }

  public CommandNode permission(final String permission) {
    this.permission = permission;
    return this;
  }

  public CommandNode then(final CommandNode child) {
    put(child.name, child);
    return this;
  }
}
