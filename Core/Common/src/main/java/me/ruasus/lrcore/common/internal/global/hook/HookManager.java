package me.ruasus.lrcore.common.internal.global.hook;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages the registration and lifecycle of hooks.
 */
public final class HookManager {
  private final Map<String, Hook> hooks = new LinkedHashMap<>();
  private final List<Hook> enabledHooks = new ArrayList<>();
  private boolean enabled;

  /**
   * Registers a hook.
   *
   * @param hook the hook to register
   * @throws IllegalArgumentException if a hook with the same identifier is already registered
   * @throws IllegalStateException if the manager has already been enabled
   */
  public void register(Hook hook) {
    if (enabled)
      throw new IllegalStateException("Cannot register hooks after the manager has been enabled.");
    Hook registered = hooks.putIfAbsent(hook.getId(), hook);
    if (registered != null)
      throw new IllegalArgumentException("A hook with the identifier '" + hook.getId() + "' is already registered.");
  }

  /**
   * Enables all registered hooks whose dependencies are available.
   */
  public void enable() {
    if (enabled)
      return;
    enabled = true;
    try {
      for (Hook hook : hooks.values()) {
        if (!hook.isAvailable())
          continue;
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