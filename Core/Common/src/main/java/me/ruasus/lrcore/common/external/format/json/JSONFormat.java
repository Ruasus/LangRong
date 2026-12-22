package me.ruasus.lrcore.common.external.format.json;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonIOException;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

/**
 * Parses and writes JSON data.
 */
public final class JSONFormat {
  private JSONFormat() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  /**
   * Parses a JSON object.
   *
   * @param reader the source reader
   * @return the parsed object, or {@code null} when the source is invalid or not an object
   * @throws IOException if an I/O error occurs
   */
  public static JsonObject parse(final Reader reader) throws IOException {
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
   * Writes a JSON object with pretty printing.
   *
   * @param writer the destination writer
   * @param root the JSON object to write
   * @throws IOException if an I/O error occurs
   */
  public static void write(final Writer writer, final JsonObject root) throws IOException {
    try {
      new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(root, writer);
    } catch (JsonIOException e) {
      throw e.getCause() instanceof IOException io ? io : new IOException(e);
    }
  }
}
