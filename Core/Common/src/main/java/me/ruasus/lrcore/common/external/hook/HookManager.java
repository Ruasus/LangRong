package me.ruasus.lrcore.common.external.hook;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;

/**
 * Manages the registration and lifecycle of hooks.
 */
public final class HookManager {
  private final LRPlugin plugin;
  private final Map<String, Hook> hooks = new LinkedHashMap<>();
  private final Map<String, String> dependencies = new LinkedHashMap<>();
  private final List<Hook> enabledHooks = new ArrayList<>();
  private boolean enabled;

  /**
   * Creates a hook manager for the supplied plugin.
   *
   * @param plugin the plugin that owns this hook manager
   */
  public HookManager(LRPlugin plugin) {
    this.plugin = plugin;
  }

  /**
   * Registers a hook without an external plugin dependency.
   *
   * @param hook the hook to register
   */
  public void register(Hook hook) {
    register(null, hook);
  }

  /**
   * Registers a hook that requires an external plugin.
   *
   * @param dependency the required plugin identifier
   * @param hook the hook to register
   */
  public void register(String dependency, Hook hook) {
    if (enabled)
      throw new IllegalStateException("Cannot register hooks after the manager has been enabled.");
    Hook registered = hooks.putIfAbsent(hook.getId(), hook);
    if (registered != null)
      throw new IllegalArgumentException("A hook with the identifier '" + hook.getId() + "' is already registered.");
    if (dependency != null)
      dependencies.put(hook.getId(), dependency);
  }

  /**
   * Enables all registered hooks whose dependencies are available.
   */
  public void enable() {
    if (enabled)
      return;
    enabled = true;
    try {
      for (Map.Entry<String, Hook> entry : hooks.entrySet()) {
        String dependency = dependencies.get(entry.getKey());
        if (dependency != null && !plugin.getBootstrap().isPluginEnabled(dependency))
          continue;
        Hook hook = entry.getValue();
        hook.enable();
        enabledHooks.add(hook);
      }
    } catch (RuntimeException | Error e) {
      disable();
      throw e;
    }
  }

  /**
   * Disables all successfully enabled hooks in reverse registration order.
   */
  public void disable() {
    for (int i = enabledHooks.size() - 1; i >= 0; i--)
      enabledHooks.get(i).disable();
    enabledHooks.clear();
    enabled = false;
  }
}
