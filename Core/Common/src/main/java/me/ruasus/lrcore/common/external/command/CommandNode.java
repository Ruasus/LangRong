package me.ruasus.lrcore.common.external.command;

import me.ruasus.lrcore.common.external.utils.Strings;

public final class CommandNode {
  private final String name;
  private String permission;

  public static CommandNode literal(final String name) {
    return new CommandNode(Strings.lower(name));
  }

  private CommandNode(final String name) {
    this.name = name;
  }

  public CommandNode permission(final String permission) {
    this.permission = permission;
    return this;
  }
}
