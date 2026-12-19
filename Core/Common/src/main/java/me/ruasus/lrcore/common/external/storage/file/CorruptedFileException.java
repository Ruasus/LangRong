package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;

public final class CorruptedFileException extends IOException {
  private static final long serialVersionUID = 1L;

  public CorruptedFileException(final String message) {
    super(message);
  }

  public CorruptedFileException(final String message, final Throwable cause) {
    super(message, cause);
  }
}
