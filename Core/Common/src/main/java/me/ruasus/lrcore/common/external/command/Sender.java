package me.ruasus.lrcore.common.external.command;

import java.util.Optional;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import me.ruasus.lrcore.api.model.LRAudience;
import me.ruasus.lrcore.api.model.LRPlayer;
import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;

/**
 * Represents a command sender and its owning plugin.
 */
public final class Sender {
  private final LRPlugin plugin;
  private final LRAudience audience;

  /**
   * Creates a sender for the specified plugin and audience.
   *
   * @param plugin the owning plugin
   * @param audience the message recipient and permission source
   */
  public Sender(final LRPlugin plugin, final LRAudience audience) {
    this.plugin = plugin;
    this.audience = audience;
  }

  /**
   * Gets the player represented by this sender.
   *
   * @return the player, or {@code null} if this sender is not a player
   */
  public LRPlayer getLRPlayer() {
    return audience instanceof LRPlayer player ? player : null;
  }

  /**
   * Gets the plugin associated with this sender.
   *
   * @return the owning plugin
   */
  public LRPlugin getPlugin() {
    return plugin;
  }

  /**
   * Sends a configured message to this sender with the plugin header.
   *
   * @param path the message path
   */
  public void sendMessage(final String path) {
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
   * Sends a configured message to this sender without the plugin header.
   *
   * @param path the message path
   * @param tags additional MiniMessage tag resolvers
   */
  public void send(final String path, final TagResolver... tags) {
    final YAMLConfigManager messages = plugin.getConfigDispatcher().getManager(YAMLConfigManager.class);
    if (messages == null)
      return;
    sendMessage(
      messages.getString("message", path, null),
      messages.getString("message", "prefix", null),
      (Component) null,
      tags
    );
  }

  /**
   * Creates MiniMessage placeholders for this sender.
   *
   * @param type the placeholder prefix
   * @return the audience placeholders
   */
  public TagResolver audienceResolver(final String type) {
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

  /**
   * Parses a MiniMessage string with additional tag resolvers.
   *
   * @param message the message string
   * @param tags additional tag resolvers
   * @return the parsed component, or empty if the message is null or empty
   */
  public Optional<Component> parse(final String message, final TagResolver... tags) {
    return parse(message, null, tags);
  }

  /**
   * Creates MiniMessage placeholders for the specified server.
   *
   * @param server the server
   * @return the server placeholders
   */
  public TagResolver serverResolver(final LRServer server) {
    return TagResolver.resolver(
      Placeholder.unparsed("lr_server_id", server.getId()),
      Placeholder.parsed("lr_server_display", server.getDisplay()),
      Placeholder.parsed("lr_server_max_players", String.valueOf(server.getMaxPlayers()))
    );
  }

  /**
   * Parses a MiniMessage string with a prefix and additional tag resolvers.
   *
   * @param message the message string
   * @param prefix the prefix placeholder value, or {@code null}
   * @param tags additional tag resolvers
   * @return the parsed component, or empty if the message is null or empty
   */
  public Optional<Component> parse(final String message, final String prefix, final TagResolver... tags) {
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
   * Parses and sends a message with a prefix, optional header, and additional tag resolvers.
   *
   * @param message the message string
   * @param prefix the prefix placeholder value, or {@code null}
   * @param header the component prepended to the message, or {@code null}
   * @param tags additional tag resolvers
   */
  public void sendMessage(final String message, final String prefix, final Component header, final TagResolver... tags) {
    parse(message, prefix, tags).ifPresent(component -> sendMessage(header != null ? header.append(component) : component));
  }

  /**
   * Checks whether this sender has the specified permission.
   *
   * @param permission the permission
   * @return {@code true} if this sender has the permission
   */
  public boolean hasPermission(final String permission) {
    return audience.hasPermission(permission);
  }

  /**
   * Sends a component to this sender.
   *
   * @param message the component
   */
  public void sendMessage(final Component message) {
    audience.sendMessage(message);
  }
}
