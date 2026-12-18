package me.ruasus.lrcore.common.external.event;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import me.ruasus.lrcore.api.event.EventSubscription;
import me.ruasus.lrcore.api.event.LREvent;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public abstract class PureEventBus<P> implements EventPublisher, LREventSubscriptionOwner, AutoCloseable {
  private final LRPlugin plugin;
  private final Map<Class<?>, List<LREventSubscription<?>>> subscriptions = new ConcurrentHashMap<>();
  private final ClassValue<List<Class<?>>> hierarchies = new ClassValue<>() {
    @Override
    protected List<Class<?>> computeValue(final Class<?> type) {
      Set<Class<?>> hierarchy = new LinkedHashSet<>();
      collect(type, hierarchy);
      return List.copyOf(hierarchy);
    }
  };

  protected PureEventBus(final LRPlugin plugin) {
    this.plugin = plugin;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public <T extends LREvent> EventSubscription<T> subscribe(final Object owner, final Class<T> eventClass, final Consumer<? super T> handler) {
    if (!eventClass.isInterface())
      throw new IllegalArgumentException("Class " + eventClass.getName() + " is not an interface.");
    LREventSubscription<T> subscription = new LREventSubscription<>(this, eventClass, handler, checkPlugin(owner));
    subscriptions.compute(eventClass, (key, list) -> {
      if (list == null)
        list = new CopyOnWriteArrayList<>();
      list.add(subscription);
      return list;
    });
    return subscription;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean shouldPost(final Class<? extends LREvent> type) {
    for (Class<?> parent : hierarchies.get(type))
      if (subscriptions.containsKey(parent))
        return true;
    return false;
  }

  public void post(final LREvent event) {
    for (Class<?> type : hierarchies.get(event.getClass()))
      for (LREventSubscription<?> subscription : subscriptions.getOrDefault(type, List.of()))
        subscription.invoke(event);
  }

  @Override
  public void unregisterHandler(final LREventSubscription<?> subscription) {
    subscriptions.computeIfPresent(subscription.getEventClass(), (key, list) -> {
      list.remove(subscription);
      return list.isEmpty() ? null : list;
    });
  }

  public void unsubscribeAll(final Object owner) {
    unregisterHandlers(checkPlugin(owner));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void close() {
    for (List<LREventSubscription<?>> list : subscriptions.values())
      for (LREventSubscription<?> subscription : list)
        subscription.close();
  }

  @Override
  public void handleException(final Class<? extends LREvent> eventClass, final RuntimeException exception) {
    plugin.getBootstrap().getPluginLogger().severe("Event handler failed: " + eventClass.getName(), exception);
  }

  public LRPlugin getPlugin() {
    return plugin;
  }

  protected abstract P checkPlugin(Object owner);

  protected void unregisterHandlers(final P owner) {
    for (List<LREventSubscription<?>> list : subscriptions.values())
      for (LREventSubscription<?> subscription : list)
        if (subscription.getPlugin() == owner)
          subscription.close();
  }

  private void collect(final Class<?> type, final Set<Class<?>> hierarchy) {
    if (type == null || !LREvent.class.isAssignableFrom(type) || (type.isInterface() && !hierarchy.add(type)))
      return;
    for (Class<?> parent : type.getInterfaces())
      collect(parent, hierarchy);
    collect(type.getSuperclass(), hierarchy);
  }
}