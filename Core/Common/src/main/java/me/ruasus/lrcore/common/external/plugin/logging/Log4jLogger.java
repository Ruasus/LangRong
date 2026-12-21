package me.ruasus.lrcore.common.external.plugin.logging;

import org.apache.logging.log4j.Logger;

public final class Log4jLogger implements PluginLogger {
  private final Logger logger;

  public Log4jLogger(Logger logger) {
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
    logger.warn(message);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void warn(String message, Throwable throwable) {
    logger.warn(message, throwable);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void severe(String message) {
    logger.error(message);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void severe(String message, Throwable throwable) {
    logger.error(message, throwable);
  }
}
