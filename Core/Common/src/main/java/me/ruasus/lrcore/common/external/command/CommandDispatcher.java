package me.ruasus.lrcore.common.external.command;

import java.util.ArrayList;
import java.util.List;

import net.kyori.adventure.text.Component;

import me.ruasus.lrcore.api.model.LRAudience;
import me.ruasus.lrcore.common.external.format.StringFormat;
import me.ruasus.lrcore.common.external.utils.Perms;

public final class CommandDispatcher {
  private final CommandNode root;

  public CommandDispatcher(final CommandNode root) {
    this.root = root;
  }

  private boolean allowed(final LRAudience audience, final CommandNode node) {
    final String permission = node.permission();
    return permission == null || Perms.has(audience::hasPermission, permission);
  }

  public void execute(final LRAudience audience, final List<String> args) {
    if (!allowed(audience, root)) {
      audience.sendMessage(Component.translatable("audience.message.no_permission"));
      return;
    }
    CommandNode node = root;
    CommandNode.Handler handler = root.handler();
    int start = 0;
    int index = 0;
    while (index < args.size()) {
      final CommandNode child = node.get(StringFormat.lower(args.get(index)));
      if (child == null)
        break;
      if (!allowed(audience, child)) {
        audience.sendMessage(Component.translatable("audience.message.no_permission"));
        return;
      }
      node = child;
      index++;
      if (node.handler() != null) {
        handler = node.handler();
        start = index;
      }
    }
    if (handler != null)
      handler.run(audience, new ArrayList<>(args.subList(start, args.size())));
  }
}
