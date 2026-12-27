package me.ruasus.lrcore.common.external.command;

public final class CommandDispatcher {
  private final CommandNode root;

  public CommandDispatcher(final CommandNode root) {
    this.root = root;
  }

  private boolean allowed(final Sender sender, final CommandNode node) {
    final String permission = node.permission();
    return permission == null || sender.hasPermission(permission);
  }
}
