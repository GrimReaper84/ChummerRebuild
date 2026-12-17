package de.shalorian.chummer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StylesheetTest {

  @Test
  void everyUsedColorVariableIsDefined() throws IOException {
    Stylesheet sheet = Stylesheet.load();
    Set<String> undefined = new TreeSet<>();
    Matcher used = Pattern.compile("-(?:ds|cr)-[a-z0-9-]+").matcher(sheet.css());
    while (used.find()) {
      if (!sheet.variables().containsKey(used.group())) {
        undefined.add(used.group());
      }
    }
    assertEquals(Set.of(), undefined);
  }

  @Test
  void colorValuesAppearOnlyInRoot() throws IOException {
    assertFalse(Pattern.compile("#[0-9a-fA-F]{3,8}\\b|rgba?\\(").matcher(Stylesheet.load().rules()).find());
  }

  /** Alle Stilklassen der Bausteine beginnen mit „app-“; ein Tippfehler ergäbe still ein ungestyltes Control. */
  @Test
  void everyComponentStyleClassHasARule() throws IOException {
    Stylesheet sheet = Stylesheet.load();
    Set<String> used = new TreeSet<>();
    try (Stream<Path> sources = Files.walk(Path.of("src/main/java/de/shalorian/chummer/view/component"))) {
      for (Path source : sources.filter(path -> path.toString().endsWith(".java")).toList()) {
        Matcher matcher = Pattern.compile("\"(app-[a-z-]+)\"").matcher(Files.readString(source));
        while (matcher.find()) {
          used.add(matcher.group(1));
        }
      }
    }
    assertTrue(used.contains("app-button-primary"), used.toString());
    used.removeIf(sheet::hasClass);
    assertEquals(Set.of(), used);
  }

  /** Schrift auf Fläche, auch beim Überfahren; 4,5:1 ist die Mindestanforderung für normalen Text. */
  @ParameterizedTest
  @CsvSource({
      "-ds-on-surface, -ds-surface-container-highest",
      "-ds-on-surface-variant, -ds-surface-container-highest",
      "-ds-outline, -ds-surface-container-high",
      "-ds-on-primary-container, -ds-primary-container",
      "-ds-on-primary, -ds-primary",
      "-ds-on-secondary-container, -ds-secondary-container",
      "-ds-on-surface, -ds-secondary-container",
      "-ds-on-error-container, -ds-error-container",
      "-ds-on-error, -ds-error",
      "-ds-on-warning-container, -ds-warning-container",
      "-ds-on-warning, -ds-warning",
      "-ds-on-stun-container, -ds-stun-container",
      "-ds-primary, -ds-surface-container-highest",
      "-ds-warning, -ds-surface-container-high",
      "-ds-error, -ds-surface-container-high",
      "-ds-on-surface, -ds-secondary-container-hover"})
  void textIsReadable(String text, String background) throws IOException {
    double contrast = Stylesheet.load().contrast(text, background);
    assertTrue(contrast >= 4.5, text + " auf " + background + ": " + contrast);
  }
}
