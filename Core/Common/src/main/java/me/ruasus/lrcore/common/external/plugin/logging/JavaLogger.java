package me.ruasus.lrcore.common.external.plugin.logging;

import java.util.logging.Level;
import java.util.logging.Logger;

public final class JavaLogger implements PluginLogger {
  private final Logger logger;

  public JavaLogger(Logger logger) {
    this.logger = logger;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void info(String message) {
    logger.info(message);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void warn(String message) {
    logger.warning(message);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void warn(String message, Throwable throwable) {
    logger.log(Level.WARNING, message, throwable);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void severe(String message) {
    logger.severe(message);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void severe(String message, Throwable throwable) {
    logger.log(Level.SEVERE, message, throwable);
  }
}
