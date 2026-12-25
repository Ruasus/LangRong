package me.ruasus.lrcore.common.internal.global.file;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class FileAccess {
  private FileAccess() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static <T> T read(final Path path, final ReaderAction<T> action) throws IOException {
    try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
      return action.read(reader);
    }
  }

  public static void write(final Path path, final WriterAction action) throws IOException {
    final Path temporary = path.resolveSibling(path.getFileName() + ".tmp");
    try {
      if (path.getParent() != null)
        Files.createDirectories(path.getParent());
      try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
        action.write(writer);
      }
      try {
        Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
      } catch (AtomicMoveNotSupportedException e) {
        Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
      }
    } catch (IOException | RuntimeException e) {
      try {
        Files.deleteIfExists(temporary);
      } catch (IOException cleanup) {
        e.addSuppressed(cleanup);
      }
      throw e;
    }
  }

  @FunctionalInterface
  public interface ReaderAction<T> {
    T read(Reader reader) throws IOException;
  }

  @FunctionalInterface
  public interface WriterAction {
    void write(Writer writer) throws IOException;
  }
}