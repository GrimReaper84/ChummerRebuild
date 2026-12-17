package de.shalorian.chummer;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** {@code style.css} als Text für Tests, ohne JavaFX-Laufzeit: Kommentare entfernt, Farbvariablen ausgelesen. */
public final class Stylesheet {

  private static final Pattern VARIABLE = Pattern.compile("(?m)^\\s*(-(?:ds|cr)-[a-z0-9-]+):\\s*([^;]+);");

  private final String css;
  private final Map<String, String> variables = new TreeMap<>();

  private Stylesheet(String css) {
    this.css = css;
    Matcher matcher = VARIABLE.matcher(css);
    while (matcher.find()) {
      variables.put(matcher.group(1), matcher.group(2).strip());
    }
  }

  public static Stylesheet load() throws IOException {
    try (InputStream in = Objects.requireNonNull(App.class.getResourceAsStream("style.css"))) {
      String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
      return new Stylesheet(text.replaceAll("(?s)/\\*.*?\\*/", ""));
    }
  }

  public String css() {
    return css;
  }

  /** Alles nach dem Block {@code .root}. */
  public String rules() {
    return css.substring(css.indexOf('}') + 1);
  }

  public Map<String, String> variables() {
    return variables;
  }

  public boolean hasClass(String styleClass) {
    return Pattern.compile("\\." + Pattern.quote(styleClass) + "(?![\\w-])").matcher(css).find();
  }

  /** Kontrast nach WCAG zwischen zwei Hex-Variablen. */
  public double contrast(String first, String second) {
    double a = luminance(variables.get(first));
    double b = luminance(variables.get(second));
    return (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
  }

  private static double luminance(String hex) {
    int rgb = Integer.parseInt(hex.substring(1), 16);
    return 0.2126 * linear(rgb >> 16) + 0.7152 * linear(rgb >> 8) + 0.0722 * linear(rgb);
  }

  private static double linear(int channel) {
    double value = (channel & 0xff) / 255.0;
    return value <= 0.04045 ? value / 12.92 : Math.pow((value + 0.055) / 1.055, 2.4);
  }
}
