package de.shalorian.chummer.model.character.armor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Objects;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Sperrgrund für „Einbauen“ auf der Rüstungsseite (GRW S. 372/373, ADR-098). */
class ArmorInstallProblemTest {

  private static Armor armor(String name) {
    ArmorData data = Objects.requireNonNull(ArmorDataLoader.findByName(name), name);
    return new Armor(data, true, data.hasVariablePrice() ? 100 : null);
  }

  @ParameterizedTest
  @ValueSource(strings = {"Panzerjacke", "Ganzkörperpanzerung", "Urban Explorer Overall", "Lederjacke/-mantel",
      "Ballistischer Schild"})
  void piecesThatTakeSomethingHaveNoProblem(String name) {
    assertNull(armor(name).installProblem());
  }

  @ParameterizedTest
  @ValueSource(strings = {"Kleidung", "Feedback-Kleidung", "Helm"})
  void piecesThatTakeNothingNameTheReason(String name) {
    assertEquals(name + " nimmt keine Modifikationen auf", armor(name).installProblem());
  }
}
