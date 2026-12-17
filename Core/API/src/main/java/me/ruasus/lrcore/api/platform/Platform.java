package me.ruasus.lrcore.api.platform;

/**
 * Provides information about the platform LangRong is running on.
 */
public interface Platform {
  /**
   * Gets the type of platform LangRong is running on.
   *
   * @return the type of platform LangRong is running on
   */
  Platform.Type getType();

  /**
   * Identifies supported platforms and their categories.
   */
  enum Type {
    BUKKIT(Category.BACKEND),
    BUNGEE(Category.PROXY),
    FABRIC(Category.BACKEND),
    FORGE(Category.BACKEND),
    NEOFORGE(Category.BACKEND),
    PAPER(Category.BACKEND),
    PURPUR(Category.BACKEND),
    VELOCITY(Category.PROXY);

    private final Category category;

    Type(Category category) {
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
      /** A platform running a game server. */
      BACKEND,
      /** A platform running a proxy server. */
      PROXY
    }
  }
}