package me.ruasus.lrcore.common.external.plugin;

import java.util.ArrayList;
import java.util.List;

import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.storage.file.FileAccessException;
import me.ruasus.lrcore.common.external.storage.file.FileDispatcher;

public abstract class PureLRPlugin<B extends LRPluginBootstrap> implements LRPlugin {
  private final B bootstrap;
  private volatile FileDispatcher fileDispatcher;

  protected PureLRPlugin(B bootstrap) {
    this.bootstrap = bootstrap;
  }

  @Override
  public final B getBootstrap() {
    return bootstrap;
  }

  @Override
  public final String getAuthor() {
    return "Ruasus";
  }

  public List<String> provideResources() {
    return new ArrayList<>(List.of("message.yml"));
  }

  @Override
  public final void load() {
    try {
      fileDispatcher = new FileDispatcher(this);
    } catch (FileAccessException e) {
      throw new IllegalStateException("Failed to initialize file dispatcher", e);
    }
    onPreLoad();
    onPostLoad();
  }

  public void onPreLoad() {}

  public void onPostLoad() {}

  @Override
  public final void enable() {
    onPreEnable();
    onPostEnable();
  }

  public void onPreEnable() {}

  public void onPostEnable() {}

  @Override
  public final void disable() {
    onPreDisable();
    onPostDisable();
  }

  public void onPreDisable() {}

  public void onPostDisable() {}
}