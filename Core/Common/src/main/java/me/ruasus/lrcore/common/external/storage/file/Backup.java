package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Backup {
  private Backup() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static Path export(final Path directory, final String name, final String extension) throws IOException {
    return Files.createFile(directory.resolve(name + extension + "-export-" + timestamp()));
  }

  public static Path backup(final Path directory, final String name, final String extension) throws IOException {
    return Files.createFile(directory.resolve(name + extension + "-broken-" + timestamp()));
  }

  public static Path migrate(final Path file, final String type) throws IOException {
    return Files.move(file, file.resolveSibling(file.getFileName() + "-" + type + "-" + timestamp()), StandardCopyOption.REPLACE_EXISTING);
  }

  private static String timestamp() {
    return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss-SSS"));
  }
}
