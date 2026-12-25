package me.ruasus.lrcore.common.external.file;

import java.io.IOException;

public final class FileAccessException extends IOException {
  public FileAccessException(final String message, final Throwable cause) {
    super(message, cause);
  }
}