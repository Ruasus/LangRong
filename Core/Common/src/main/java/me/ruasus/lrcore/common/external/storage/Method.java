package me.ruasus.lrcore.common.external.storage;

public interface Method {
  Method.Type getType();

  enum Type implements Method {
    H2(Category.EMBEDDED),
    SQLITE(Category.EMBEDDED),
    JSON(Category.FILE),
    HOCON(Category.FILE),
    YAML(Category.FILE),
    TOML(Category.FILE),
    MARIADB(Category.RELATIONAL),
    MYSQL(Category.RELATIONAL),
    POSTGRESQL(Category.RELATIONAL);

    private final Category category;

    Type(Category category) {
      this.category = category;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Type getType() {
      return this;
    }

    public Category getCategory() {
      return category;
    }

    public enum Category {
      EMBEDDED,
      FILE,
      RELATIONAL
    }
  }
}
