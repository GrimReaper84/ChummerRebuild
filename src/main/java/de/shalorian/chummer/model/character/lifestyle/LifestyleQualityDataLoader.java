package de.shalorian.chummer.model.character.lifestyle;

import static de.shalorian.chummer.utils.XmlUtils.childText;
import static de.shalorian.chummer.utils.XmlUtils.children;
import static de.shalorian.chummer.utils.XmlUtils.firstChild;

import de.shalorian.chummer.model.character.DataPaths;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/** Lädt die Lebensstilgaben und -handicaps ({@code lifestyle_qualities.xml}) einmal und hält sie im Cache. */
public final class LifestyleQualityDataLoader {

  private static @Nullable Map<String, LifestyleQualityData> cache;

  private LifestyleQualityDataLoader() {
  }

  public static synchronized @NonNull Map<String, LifestyleQualityData> getAll() {
    if (cache == null) {
      cache = Collections.unmodifiableMap(load());
    }
    return cache;
  }

  public static @Nullable LifestyleQualityData findByName(@NonNull String name) {
    return getAll().get(name);
  }

  private static @NonNull Map<String, LifestyleQualityData> load() {
    try (InputStream in = LifestyleQualityDataLoader.class.getResourceAsStream(DataPaths.LIFESTYLE_QUALITIES_XML)) {
      if (in == null) {
        throw new IllegalStateException("lifestyle_qualities.xml nicht gefunden");
      }
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
      Document doc = factory.newDocumentBuilder().parse(in);
      Map<String, LifestyleQualityData> map = new LinkedHashMap<>();
      for (Element el : children(doc.getDocumentElement(), "quality")) {
        LifestyleQualityData data = parse(el);
        map.put(data.name(), data);
      }
      return map;
    } catch (Exception e) {
      throw new RuntimeException("Fehler beim Laden von lifestyle_qualities.xml", e);
    }
  }

  private static @NonNull LifestyleQualityData parse(@NonNull Element el) {
    String group = childText(el, "group");
    String dice = childText(el, "arrearsdice");
    List<String> excludes = new ArrayList<>();
    Element list = firstChild(el, "excludes");
    if (list != null) {
      NodeList children = list.getElementsByTagName("quality");
      for (int i = 0; i < children.getLength(); i++) {
        excludes.add(children.item(i).getTextContent().trim());
      }
    }
    return new LifestyleQualityData(childText(el, "name"), Integer.parseInt(childText(el, "lp")),
        childText(el, "source"), Integer.parseInt(childText(el, "page")), childText(el, "note"),
        group.isEmpty() ? null : group, excludes, dice.isEmpty() ? 0 : Integer.parseInt(dice));
  }
}
