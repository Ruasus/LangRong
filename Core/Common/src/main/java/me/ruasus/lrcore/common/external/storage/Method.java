package me.ruasus.lrcore.common.external.storage;

public enum Method {
  H2(Category.EMBEDDED),
  SQLITE(Category.EMBEDDED),
  JSON(Category.FILE),
  YAML(Category.FILE),
  MARIADB(Category.RELATIONAL),
  MYSQL(Category.RELATIONAL),
  POSTGRESQL(Category.RELATIONAL);

  private final Category category;

  Method(Category category) {
    this.category = category;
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
