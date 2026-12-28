package me.ruasus.lrcore.common.external.command;

import java.util.Optional;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import me.ruasus.lrcore.api.model.LRPlayer;
import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;

public interface Sender {
  LRPlayer getLRPlayer();

  LRPlugin getPlugin();

  default void sendMessage(final String path) {
    final LRPlugin plugin = getPlugin();
    final YAMLConfigManager messages = plugin.getConfigDispatcher().getManager(YAMLConfigManager.class);
    if (messages == null)
      return;
    sendMessage(
      messages.getString("message", path, null),
      messages.getString("message", "prefix", null),
      MiniMessage.miniMessage().deserialize("<white>[<b><gradient:#00FF00:#AAFFAA>" + plugin.getPluginName() + "<reset><white>] ")
    );
  }

  default void send(final String path, final TagResolver... tags) {
    final YAMLConfigManager messages = getPlugin().getConfigDispatcher().getManager(YAMLConfigManager.class);
    if (messages == null)
      return;
    sendMessage(
      messages.getString("message", path, null),
      messages.getString("message", "prefix", null),
      (Component) null,
      tags
    );
  }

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

  boolean hasPermission(String permission);

  void sendMessage(Component message);
}
