package me.ruasus.lrcore.common.external.utils;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

import com.google.gson.JsonParser;

public final class Avatars {
  private Avatars() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static String get(final UUID uuid) {
    return "https://mc-heads.net/avatar/" + uuid;
  }

  public static String get(final UUID uuid, final String textures) {
    if (textures != null) {
      try {
        String url = JsonParser.parseString(new String(Base64.getDecoder().decode(textures), StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
        return "https://mc-heads.net/avatar/" + url.substring(url.lastIndexOf('/') + 1);
      } catch (RuntimeException e) {}
    }
    return get(uuid);
  }

  public static String get(final UUID uuid, final URL skin) {
    return skin != null ? "https://mc-heads.net/avatar/" + skin.toString().substring(skin.toString().lastIndexOf('/') + 1) : get(uuid);
  }
}