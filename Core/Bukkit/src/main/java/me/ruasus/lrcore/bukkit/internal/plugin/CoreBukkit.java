package me.ruasus.lrcore.bukkit.internal.plugin;

import java.util.Arrays;

import org.bukkit.Bukkit;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.bukkit.internal.event.BukkitEventBus;
import me.ruasus.lrcore.bukkit.internal.listener.BukkitListener;
import me.ruasus.lrcore.bukkit.internal.model.BukkitPlayer;
import me.ruasus.lrcore.bukkit.internal.model.BukkitServer;
import me.ruasus.lrcore.common.external.command.CommandDispatcher;
import me.ruasus.lrcore.common.external.command.CommandNode;
import me.ruasus.lrcore.common.external.event.PureEventBus;
import me.ruasus.lrcore.common.external.plugin.config.yaml.YAMLConfigManager;
import me.ruasus.lrcore.common.internal.backend.plugin.AbsCore;
import me.ruasus.lrcore.common.internal.global.storage.ServerSchema;

public class CoreBukkit extends AbsCore<BukkitBootstrap> {
  public CoreBukkit(final BukkitBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected void setupManagers() {
    final BukkitServer server = new BukkitServer(getConfigDispatcher().getManager(YAMLConfigManager.class).getString("config", "id", "bukkit"));
    getServerManager().putServer(server);
    Bukkit.getOnlinePlayers().forEach(player -> getPlayerManager().putPlayer(new BukkitPlayer(player)));
    getBootstrap().getScheduler().executeAsync(() -> getStorage().ifPresent(storage -> storage.register(ServerSchema.INSTANCE).upsert(new ServerSchema.Value(server.getId(), server.getMaxPlayers()))));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPostEnable() {
    super.onPostEnable();
    Bukkit.getPluginManager().registerEvents(new BukkitListener(this), getBootstrap());
    registerCommand();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected PureEventBus<?> provideEventBus() {
    return new BukkitEventBus(this);
  }

  private void registerCommand() {
    final CommandDispatcher dispatcher = new CommandDispatcher(CommandNode.named("lrcorebukkit")
      .then(CommandNode.named("platform"))
      .then(CommandNode.named("player"))
      .then(CommandNode.named("server")));
    getBootstrap().getCommand("lrcorebukkit").setExecutor((sender, command, label, args) -> {
      if (sender instanceof Player player)
        dispatcher.execute(new BukkitPlayer(player), Arrays.asList(args));
      else if (sender instanceof ConsoleCommandSender)
        dispatcher.execute(getBootstrap().getConsole(), Arrays.asList(args));
      else return false;
      return true;
    });
  }
}
