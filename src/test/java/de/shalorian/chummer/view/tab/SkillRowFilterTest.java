package de.shalorian.chummer.view.tab;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.Test;

class SkillRowFilterTest {

  private static final String PISTOLEN = "Pistolen GES · Kampf Feuerwaffen";

  private static SkillRowFilter filter(String query, boolean learnedOnly, String... collapsed) {
    return new SkillRowFilter(query, learnedOnly, Set.of(collapsed));
  }

  @Test
  void ohneEinschraenkungIstAllesSichtbar() {
    assertTrue(filter("", false).shows(PISTOLEN, "Feuerwaffen", false));
  }

  @Test
  void sucheTrifftNameAttributKategorieUndGruppe() {
    for (String query : new String[] {"pist", "GES", "kampf", "feuer", " pistolen ", "ges pist"}) {
      assertTrue(filter(query, false).shows(PISTOLEN, null, false), query);
    }
    assertFalse(filter("gewehr", false).shows(PISTOLEN, null, false));
  }

  @Test
  void nurGelernteBlendetWertNullAus() {
    assertFalse(filter("", true).shows(PISTOLEN, null, false));
    assertTrue(filter("", true).shows(PISTOLEN, null, true));
    assertFalse(filter("pist", true).shows(PISTOLEN, null, false));
  }

  @Test
  void zugeklappteGruppeVerbirgtNurIhreMitglieder() {
    SkillRowFilter filter = filter("", false, "Feuerwaffen");
    assertFalse(filter.shows(PISTOLEN, "Feuerwaffen", true));
    assertTrue(filter.shows("Feuerwaffen", null, true));
    assertTrue(filter.shows("Klettern", "Athletik", true));
  }

  @Test
  void sucheFindetAuchInZugeklapptenGruppen() {
    assertTrue(filter("pist", false, "Feuerwaffen").shows(PISTOLEN, "Feuerwaffen", false));
    assertFalse(filter("  ", false, "Feuerwaffen").shows(PISTOLEN, "Feuerwaffen", false));
  }
}
