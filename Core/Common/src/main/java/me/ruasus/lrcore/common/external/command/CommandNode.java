package me.ruasus.lrcore.common.external.command;

import java.util.List;

import me.ruasus.lrcore.api.model.LRAudience;
import me.ruasus.lrcore.common.external.format.StringFormat;
import me.ruasus.lrcore.common.external.model.manager.MapManager;

public final class CommandNode extends MapManager<String, CommandNode> {
  private final String name;
  private final String permission;
  private Handler handler;

  private CommandNode(final String name, final String permission) {
    this.name = StringFormat.lower(name);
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

  public Handler handler() {
    return handler;
  }

  public CommandNode executes(final Handler handler) {
    this.handler = handler;
    return this;
  }

  public CommandNode then(final CommandNode child) {
    put(child.name, child);
    return this;
  }

  @FunctionalInterface
  public interface Handler {
    void run(LRAudience audience, List<String> args);
  }
}
