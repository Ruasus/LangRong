package me.ruasus.lrcore.common.internal.global.hook;

import java.util.ArrayList;
import java.util.List;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

/**
 * Manages the registration and lifecycle of hooks.
 */
public final class HookManager extends MapManager<String, Hook> {
  private final LRPlugin plugin;
  private final List<Hook> registeredHooks = new ArrayList<>();
  private final List<Hook> enabledHooks = new ArrayList<>();
  private boolean enabled;

  /**
   * Creates a hook manager for the supplied plugin.
   *
   * @param plugin the plugin that owns this hook manager
   */
  public HookManager(final LRPlugin plugin) {
    this.plugin = plugin;
  }

  /**
   * Registers a hook.
   *
   * @param hook the hook to register
   * @throws IllegalArgumentException if a hook with the same identifier is already registered
   * @throws IllegalStateException if the manager has already been enabled
   */
  public void register(final Hook hook) {
    if (enabled)
      throw new IllegalStateException("Cannot register hooks after the manager has been enabled.");
    if (contains(hook.getId()))
      throw new IllegalArgumentException("A hook with the identifier '" + hook.getId() + "' is already registered.");
    put(hook.getId(), hook);
    registeredHooks.add(hook);
  }

  /**
   * Enables all registered hooks whose dependencies are available.
   */
  public void enable() {
    if (enabled)
      return;
    enabled = true;
    try {
      for (final Hook hook : registeredHooks) {
        if (!plugin.getBootstrap().isPluginEnabled(hook.getId()))
          continue;
        hook.enable();
        enabledHooks.add(hook);
      }
    } catch (final RuntimeException | Error exception) {
      disable();
      throw exception;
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
