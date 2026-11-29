package de.shalorian.chummer.model.character.metatype;

import static de.shalorian.chummer.utils.XmlUtils.childText;

import de.shalorian.chummer.model.character.DataPaths;
import de.shalorian.chummer.model.character.attribute.AttributeRange;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.quality.QualityDataLoader;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class MetatypeDataLoader {

  private static @Nullable List<MetatypeData> cache;


  private MetatypeDataLoader() {
  }

  public static synchronized @NonNull List<MetatypeData> getAllMetatypes() {
    if (cache == null) {
      cache = Collections.unmodifiableList(validated(loadFromXml()));
    }
    return cache;
  }

  /** Bricht ab, wenn eine angeborene Quality nicht im Katalog steht (Datenfehler, nicht erst beim Anlegen). */
  private static @NonNull List<MetatypeData> validated(@NonNull List<MetatypeData> metatypes) {
    for (MetatypeData m : metatypes) {
      for (MetatypeQuality q : m.qualities()) {
        if (QualityDataLoader.findByName(q.name()) == null) {
          throw new IllegalStateException("Unbekannte Quality \"%s\" bei Metatyp %s".formatted(q.name(), m.name()));
        }
      }
    }
    return metatypes;
  }

  public static @NonNull MetatypeData find(@NonNull String name) {
    return getAllMetatypes().stream()
        .filter(m -> m.name().equals(name))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Unbekannter Metatyp: \"" + name + "\""));
  }

  private static @NonNull List<MetatypeData> loadFromXml() {
    try (InputStream in = MetatypeDataLoader.class.getResourceAsStream(DataPaths.METATYPES_XML)) {
      if (in == null) {
        throw new IllegalStateException("metatypes.xml nicht gefunden");
      }

      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
      Document doc = factory.newDocumentBuilder().parse(in);
      doc.getDocumentElement().normalize();

      List<MetatypeData> list = new ArrayList<>();
      NodeList children = doc.getDocumentElement().getChildNodes();

      for (int i = 0; i < children.getLength(); i++) {
        Node node = children.item(i);
        if (!(node instanceof Element metatypeEl)) {
          continue;
        }

        String baseName = metatypeEl.getAttribute("name");
        MetatypeData base = parseEntry(metatypeEl, baseName, null);
        list.add(base);

        NodeList grandchildren = metatypeEl.getChildNodes();
        for (int j = 0; j < grandchildren.getLength(); j++) {
          Node child = grandchildren.item(j);
          if (child instanceof Element variant && "variant".equals(variant.getTagName())) {
            list.add(parseEntry(variant, baseName, base));
          }
        }
      }
      return list;
    } catch (Exception e) {
      throw new RuntimeException("Fehler beim Laden von metatypes.xml", e);
    }
  }

  /**
   * Liest einen Metatyp oder, mit {@code base}, eine Metavariante. Eine Variante teilt Attributspannen, Edge und
   * Bewegung mit ihrem Grundmetatyp (RK S. 74) und übernimmt sie, wenn sie keine eigenen angibt; GP, Quelle, Seite und
   * angeborene Qualities sind ihre eigenen.
   */
  private static @NonNull MetatypeData parseEntry(@NonNull Element el, @NonNull String baseName,
      @Nullable MetatypeData base) {
    String name = el.getAttribute("name");
    int bp = Integer.parseInt(el.getAttribute("bp"));
    Map<AttributeType, AttributeRange> ranges = new EnumMap<>(AttributeType.class);
    List<MetatypeQuality> qualities = new ArrayList<>();
    AttributeRange edgeRange = base == null ? null : base.edgeRange();
    Movement movement = base == null ? null : base.movement();
    if (base != null) {
      ranges.putAll(base.ranges());
    }

    NodeList children = el.getChildNodes();
    for (int i = 0; i < children.getLength(); i++) {
      Node child = children.item(i);
      if (!(child instanceof Element childEl)) {
        continue;
      }
      switch (childEl.getTagName()) {
        case "attribute" -> {
          AttributeType type = AttributeType.valueOf(childEl.getAttribute("name"));
          int min = Integer.parseInt(childEl.getAttribute("min"));
          int max = Integer.parseInt(childEl.getAttribute("max"));
          ranges.put(type, new AttributeRange(min, max));
        }
        case "edge" -> {
          int min = Integer.parseInt(childEl.getAttribute("min"));
          int max = Integer.parseInt(childEl.getAttribute("max"));
          edgeRange = new AttributeRange(min, max);
        }
        case "movement" -> movement = new Movement(Integer.parseInt(childEl.getAttribute("walk")),
            Integer.parseInt(childEl.getAttribute("run")));
        case "qualities" -> qualities.addAll(extractQualities(childEl));
        default -> { /* source, page, variant: siehe unten bzw. eigener Eintrag */ }
      }
    }

    if (edgeRange == null) {
      throw new IllegalStateException("Kein <edge>-Bereich für Metatyp \"" + name + "\"");
    }
    if (movement == null) {
      throw new IllegalStateException("Keine <movement>-Angabe für Metatyp \"" + name + "\"");
    }
    String pageText = childText(el, "page");
    return new MetatypeData(name, bp, base != null, baseName,
        Collections.unmodifiableMap(ranges),
        edgeRange,
        List.copyOf(qualities),
        movement,
        childText(el, "source"),
        pageText.isEmpty() ? 0 : Integer.parseInt(pageText));
  }

  /** Alle {@code <quality>} in {@code <qualities>} (auch unter {@code <positive>}/{@code <negative>}) mit Auswahl. */
  private static @NonNull List<MetatypeQuality> extractQualities(@NonNull Element qualitiesEl) {
    NodeList qNodes = qualitiesEl.getElementsByTagName("quality");
    List<MetatypeQuality> result = new ArrayList<>();
    for (int i = 0; i < qNodes.getLength(); i++) {
      if (qNodes.item(i) instanceof Element q) {
        result.add(new MetatypeQuality(q.getTextContent().trim(), q.getAttribute("choice")));
      }
    }
    return result;
  }

}