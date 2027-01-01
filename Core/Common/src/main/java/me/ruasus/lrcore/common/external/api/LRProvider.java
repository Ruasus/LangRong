package me.ruasus.lrcore.common.external.api;

public final class LRProvider {
  private LRProvider() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static LRCore get() {
    return (LRCore) me.ruasus.lrcore.api.LRProvider.get();
  }
}
