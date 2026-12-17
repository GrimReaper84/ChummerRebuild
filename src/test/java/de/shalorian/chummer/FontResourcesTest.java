package de.shalorian.chummer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.fontbox.ttf.TTFParser;
import org.apache.fontbox.ttf.TrueTypeFont;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class FontResourcesTest {

  /**
   * JavaFX findet eine Schrift nur unter dem Familiennamen der Datei und wertet nur den ersten Namen einer Liste aus.
   * Ein anderer Name (früher „Chakra Petch“ ohne passende Datei) zeigt ohne Meldung die Systemschrift.
   */
  @Test
  void stylesheetNamesOnlyBundledFamilies() throws IOException {
    Set<String> bundled = new TreeSet<>();
    for (String file : App.FONTS) {
      bundled.add(family(file));
    }
    Set<String> missing = new TreeSet<>();
    Matcher matcher = Pattern.compile("-fx-font-family:\\s*([^;]+);").matcher(Stylesheet.load().css());
    while (matcher.find()) {
      missing.add(matcher.group(1).replace("\"", "").strip());
    }
    missing.removeAll(bundled);
    assertEquals(Set.of(), missing);
  }

  @ParameterizedTest
  @ValueSource(strings = {"OFL-Inter.txt", "OFL-ChakraPetch.txt", "OFL-JetBrainsMono.txt"})
  void licenseTextsAreBundled(String file) {
    assertNotNull(App.class.getResource("fonts/" + file));
  }

  private static String family(String file) throws IOException {
    try (InputStream in = Objects.requireNonNull(App.class.getResourceAsStream("fonts/" + file), file);
        TrueTypeFont font = new TTFParser().parse(new RandomAccessReadBuffer(in.readAllBytes()))) {
      return font.getNaming().getFontFamily();
    }
  }
}
