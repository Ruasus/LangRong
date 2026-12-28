package me.ruasus.lrcore.common.external.command;

import java.util.Optional;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import me.ruasus.lrcore.api.model.LRPlayer;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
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
   * Gets the plugin associated with this sender.
   *
   * @return the owning plugin
   */
  LRPlugin getPlugin();

  default void sendMessage(final String path) {
    final LRPlugin plugin = getPlugin();
    if (plugin == null || plugin.getConfigDispatcher() == null)
      return;
    final YAMLConfigManager messages = plugin.getConfigDispatcher().getManager(YAMLConfigManager.class);
    if (messages == null)
      return;
    sendMessage(
      messages.getString("message", path, null),
      messages.getString("message", "prefix", null),
      MiniMessage.miniMessage().deserialize("<white>[<b><gradient:#00FF00:#AAFFAA>" + plugin.getPluginName() + "<reset><white>] ")
    );
  }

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

  default Optional<Component> parse(final String message, final TagResolver... tags) {
    return parse(message, null, tags);
  }

  default TagResolver serverResolver(final LRServer server) {
    return TagResolver.resolver(
      Placeholder.unparsed("lr_server_id", server.getId()),
      Placeholder.parsed("lr_server_display", server.getDisplay()),
      Placeholder.parsed("lr_server_max_players", String.valueOf(server.getMaxPlayers()))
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

  default void sendMessage(final String message, final String prefix, final Component header, final TagResolver... tags) {
    parse(message, prefix, tags).ifPresent(component -> sendMessage(header != null ? header.append(component) : component));
  }

  /**
   * Checks whether this sender has the specified permission.
   *
   * @param permission the permission to check
   * @return {@code true} if the sender has this permission
   */
  boolean hasPermission(String permission);

  /**
   * Sends a message to this sender.
   *
   * @param message the message to send
   */
  void sendMessage(Component message);
}
