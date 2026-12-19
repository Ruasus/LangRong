package me.ruasus.lrcore.common.external.storage.file.json;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import me.ruasus.lrcore.common.external.plugin.LRPlugin;
import me.ruasus.lrcore.common.external.storage.file.PureFileManager;

public final class JSONManager extends PureFileManager<JsonObject> {
  protected JSONManager(LRPlugin plugin) {
    super(plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getExtension() {
    return ".json";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected JsonObject parse(final Reader reader) throws IOException {
    try {
      final JsonElement root = JsonParser.parseReader(reader);
      return root.isJsonObject() ? root.getAsJsonObject() : null;
    } catch (JsonIOException e) {
      throw e.getCause() instanceof IOException io ? io : new IOException(e);
    } catch (JsonParseException e) {
      return null;
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected void write(final Writer writer, final JsonObject root) throws IOException {
    try {
      new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(root, writer);
    } catch (JsonIOException e) {
      throw e.getCause() instanceof IOException io ? io : new IOException(e);
    }
  }
}