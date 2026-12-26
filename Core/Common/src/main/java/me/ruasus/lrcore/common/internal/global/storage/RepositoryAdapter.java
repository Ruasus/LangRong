package me.ruasus.lrcore.common.internal.global.storage;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

import me.ruasus.lrcore.common.external.storage.Repository;

abstract class RepositoryAdapter<K, V> implements Repository<K, V> {
  protected abstract <T> T use(final Function<Repository<K, V>, T> action);

  /**
   * {@inheritDoc}
   */
  @Override
  public Optional<V> find(final K key) {
    return use(repository -> repository.find(key));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<V> findAll() {
    return use(Repository::findAll);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean insertIfAbsent(final V value) {
    return use(repository -> repository.insertIfAbsent(value));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void upsert(final V value) {
    use(repository -> {
      repository.upsert(value);
      return null;
    });
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean update(final K key, final Predicate<V> condition, final UnaryOperator<V> updater) {
    return use(repository -> repository.update(key, condition, updater));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void delete(final K key) {
    use(repository -> {
      repository.delete(key);
      return null;
    });
  }
}
