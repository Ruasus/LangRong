package me.ruasus.lrcore.common.external.command;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

import me.ruasus.lrcore.common.external.model.manager.MapManager;

public final class CommandNode extends MapManager<String, CommandNode> {
  private final String name;
  private final BiFunction<Sender, String, Collection<String>> suggestions;
  private CommandNode argumentChild;
  private String permission;
  private Handler handler;

  private CommandNode(final String name, final BiFunction<Sender, String, Collection<String>> suggestions) {
    this.name = name;
    this.suggestions = suggestions;
  }

  public static CommandNode argument(final BiFunction<Sender, String, Collection<String>> suggestions) {
    return new CommandNode("", suggestions);
  }

  public static CommandNode literal(final String name) {
    return new CommandNode(name, null);
  }

  public CommandNode executes(final Handler handler) {
    this.handler = handler;
    return this;
  }

  public CommandNode permission(final String permission) {
    this.permission = permission;
    return this;
  }

  public CommandNode then(final CommandNode child) {
    if (child.suggestions != null)
      argumentChild = child;
    else
      put(child.name, child);
    return this;
  }

  public CommandNode argumentChild() {
    return argumentChild;
  }

  public Map<String, CommandNode> children() {
    return getAll();
  }

  public Handler handler() {
    return handler;
  }

  public String name() {
    return name;
  }

  public String permission() {
    return permission;
  }

  public BiFunction<Sender, String, Collection<String>> suggestions() {
    return suggestions;
  }

  @FunctionalInterface
  public interface Handler {
    void run(Sender sender, List<String> args);
  }
}
