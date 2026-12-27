package me.ruasus.lrcore.common.external.command;

public final class CommandNode {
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
}
