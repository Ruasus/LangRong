package me.ruasus.lrcore.common.external.plugin.config;

import java.util.List;

public interface ConfigReloadListener {
  void onConfigReload(List<String> names);
}
