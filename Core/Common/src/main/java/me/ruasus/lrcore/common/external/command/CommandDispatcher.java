package me.ruasus.lrcore.common.external.command;

public final class CommandDispatcher {
  private boolean allowed(final Sender sender, final CommandNode node) {
    final String permission = node.permission();
    return permission == null || sender.hasPermission(permission);
  }
}
