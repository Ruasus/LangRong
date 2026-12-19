package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;

public final class CorruptedFileException extends IOException {
  public CorruptedFileException(final String message, final Throwable cause) {
    super(message, cause);
  }
}
