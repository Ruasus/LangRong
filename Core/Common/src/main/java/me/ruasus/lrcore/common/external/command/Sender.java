package me.ruasus.lrcore.common.external.command;

import java.util.Optional;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import me.ruasus.lrcore.api.model.LRPlayer;
import me.ruasus.lrcore.api.model.LRServer;

/**
 * Represents the source that executes a command.
 */
public interface Sender {
  /**
   * Gets the player represented by this sender.
   *
   * @return the player, or {@code null} if this sender is not a player
   */
  LRPlayer getLRPlayer();

  /**
   * Creates MiniMessage placeholders for this sender.
   *
   * @param type the placeholder prefix
   * @return the audience placeholders
   */
  default TagResolver audienceResolver(final String type) {
    final LRPlayer player = getLRPlayer();
    if (player == null)
      return Placeholder.unparsed(type + "_name", "System");
    final LRServer previous = player.getPreviousServer();
    final LRServer current = player.getCurrentServer();
    return TagResolver.resolver(
      Placeholder.unparsed(type + "_name", player.getName()),
      Placeholder.parsed(type + "_avatar", player.getAvatar()),
      Placeholder.parsed(type + "_ping", String.valueOf(player.getPing())),
      Placeholder.parsed(type + "_prefix", player.getPrefix()),
      Placeholder.parsed(type + "_suffix", player.getSuffix()),
      Placeholder.parsed(type + "_world", player.getWorld()),
      Placeholder.parsed(type + "_previous_server", previous != null ? previous.getDisplay() : ""),
      Placeholder.parsed(type + "_current_server", current != null ? current.getDisplay() : "")
    );
  }

  default Optional<Component> parse(final String message, final String prefix, final TagResolver... tags) {
    if (message == null || message.isEmpty())
      return Optional.empty();
    return Optional.of(MiniMessage.miniMessage().deserialize(message,
      TagResolver.resolver(
        audienceResolver("lr_player"),
        TagResolver.resolver(tags),
        prefix != null ? Placeholder.parsed("prefix", prefix) : TagResolver.empty()
      )
    ));
  }

  /**
   * Checks whether this sender has the specified permission.
   *
   * @param permission the permission to check
   * @return `true` if the sender has the specified permission
   */
  boolean hasPermission(String permission);

  /**
   * Sends a message to this sender.
   *
   * @param message the message to send
   */
  void sendMessage(Component message);
}
