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
    return Files.createFile(directory.resolve(name + ".export-" + timestamp() + extension));
  }

  public static Path backup(final Path directory, final String name, final String extension) throws IOException {
    return Files.createFile(directory.resolve(name + ".broken-" + timestamp() + extension));
  }

  public static Path migrate(final Path file, final String type) throws IOException {
    final String name = file.getFileName().toString();
    final int extensionIndex = name.lastIndexOf('.');
    final String filename = extensionIndex < 0 ? name : name.substring(0, extensionIndex);
    final String extension = extensionIndex < 0 ? "" : name.substring(extensionIndex);
    return Files.move(file, file.resolveSibling(filename + "." + type + "-" + timestamp() + extension), StandardCopyOption.REPLACE_EXISTING);
  }

  private static String timestamp() {
    return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss-SSS"));
  }
}
