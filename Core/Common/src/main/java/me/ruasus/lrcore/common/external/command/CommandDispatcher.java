package me.ruasus.lrcore.common.external.command;

import java.util.ArrayList;
import java.util.List;

import me.ruasus.lrcore.common.external.format.StringFormat;

public final class CommandDispatcher {
  private final CommandNode root;

  public CommandDispatcher(final CommandNode root) {
    this.root = root;
  }

  public List<String> complete(final Sender sender, final List<String> args) {
    if (!allowed(sender, root))
      return List.of();
    CommandNode node = root;
    for (int index = 0; index < args.size() - 1; index++) {
      CommandNode child = node.children().get(StringFormat.lower(args.get(index)));
      if (child == null)
        child = node.argumentChild();
      if (child == null || !allowed(sender, child))
        return List.of();
      node = child;
    }
    String partial = args.isEmpty() ? "" : StringFormat.lower(args.get(args.size() - 1));
    List<String> suggestions = new ArrayList<>();
    for (CommandNode child : node.children().values())
      if (allowed(sender, child) && child.name().startsWith(partial))
        suggestions.add(child.name());
    CommandNode argument = node.argumentChild();
    if (argument == null || !allowed(sender, argument))
      return suggestions;
    for (String option : argument.suggestions().apply(sender, partial))
      if (StringFormat.lower(option).startsWith(partial))
        suggestions.add(option);
    return suggestions;
  }

  public void execute(final Sender sender, final List<String> args) {
    if (!allowed(sender, root))
      return;
    CommandNode node = root;
    CommandNode.Handler handler = root.handler();
    List<String> consumed = new ArrayList<>();
    List<String> prefix = new ArrayList<>();
    int start = 0;
    int index = 0;
    while (index < args.size()) {
      String token = args.get(index);
      CommandNode child = node.children().get(StringFormat.lower(token));
      if (child == null) {
        child = node.argumentChild();
        if (child == null)
          break;
        consumed.add(token);
      }
      if (!allowed(sender, child))
        return;
      node = child;
      index++;
      if (node.handler() != null) {
        handler = node.handler();
        prefix = new ArrayList<>(consumed);
        start = index;
      }
    }
    if (handler == null)
      return;
    prefix.addAll(args.subList(start, args.size()));
    handler.run(sender, prefix);
  }

  private boolean allowed(final Sender sender, final CommandNode node) {
    String permission = node.permission();
    if (permission == null || sender.hasPermission(permission))
      return true;
    int index = permission.lastIndexOf('.');
    while (index > 0) {
      if (sender.hasPermission(permission.substring(0, index) + ".*"))
        return true;
      index = permission.lastIndexOf('.', index - 1);
    }
    return false;
  }
}
