package me.ruasus.lrcore.api.platform;

/**
 * Identifies supported platforms and their categories.
 */
public enum Platform {
  BUKKIT(Category.BACKEND),
  BUNGEE(Category.PROXY),
  FABRIC(Category.BACKEND),
  FOLIA(Category.BACKEND),
  FORGE(Category.BACKEND),
  NEOFORGE(Category.BACKEND),
  PAPER(Category.BACKEND),
  PURPUR(Category.BACKEND),
  VELOCITY(Category.PROXY);

  private final Category category;

  Platform(final Category category) {
    this.category = category;
  }

  /**
   * Gets the category this platform belongs to.
   *
   * @return the platform category
   */
  public Category getCategory() {
    return category;
  }

  /**
   * Categorizes platforms by their server architecture.
   */
  public enum Category {
    BACKEND,
    PROXY
  }
}
