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

  public static Path migrate(final Path file, final String type) throws IOException {
    final Path to = file.resolveSibling(file.getFileName() + "." + type + "-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss-SSS")));
    return Files.move(file, to, StandardCopyOption.REPLACE_EXISTING);
  }
}
