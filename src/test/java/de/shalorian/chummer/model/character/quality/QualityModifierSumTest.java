package de.shalorian.chummer.model.character.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/** Summe der parametrisierten Gaben-Wirkungen mit synthetischen Katalogeinträgen. */
class QualityModifierSumTest {

  private static QualityData gift(String name, QualitySelection selection, QualityModifier... modifiers) {
    return new QualityData(name, 5, QualityType.POSITIVE, Set.of(), 1, "RC", "Test", selection,
        selection == QualitySelection.NONE ? "" : "Fertigkeit", "",
        new QualityRules(null, false, List.of(), List.of(), List.of(), false, false, false, false), 1, 0, List.of(modifiers));
  }

  @Test
  void sumsMatchingTargetsIncludingGroupAndSelection() {
    Character c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    c.loadSelectedQuality(gift("A", QualitySelection.NONE,
        new QualityModifier(QualityModifierKind.SKILL_RATING, "Infiltration", 1),
        new QualityModifier(QualityModifierKind.SKILL_DICE, "Infiltration", 2)), false, "");
    c.loadSelectedQuality(gift("B", QualitySelection.NONE,
        new QualityModifier(QualityModifierKind.SKILL_RATING, "group:Heimlichkeit", 1)), false, "");
    c.loadSelectedQuality(gift("C", QualitySelection.SKILL,
        new QualityModifier(QualityModifierKind.SKILL_RATING, QualityModifier.SELECT, 1)), false, "Infiltration");

    List<String> infiltration = List.of("Infiltration", "group:Heimlichkeit");
    assertEquals(3, c.qualityModifierSum(QualityModifierKind.SKILL_RATING, infiltration));
    assertEquals(2, c.qualityModifierSum(QualityModifierKind.SKILL_DICE, infiltration));
    assertEquals(1, c.qualityModifierSum(QualityModifierKind.SKILL_RATING, List.of("Verkleiden", "group:Heimlichkeit")));
    assertEquals(0, c.qualityModifierSum(QualityModifierKind.SKILL_RATING, List.of("Laufen")));
    assertEquals(List.of("A", "B", "C (Infiltration)"),
        c.qualityModifierNames(QualityModifierKind.SKILL_RATING, infiltration));
  }

  @Test
  void untargetedKinds() {
    Character c = new Character("Test", MetatypeDataLoader.find("Mensch"));
    assertEquals(0, c.qualityModifierSum(QualityModifierKind.PHYSICAL_BOXES));
    c.loadSelectedQuality(gift("Zäh", QualitySelection.NONE,
        new QualityModifier(QualityModifierKind.PHYSICAL_BOXES, "", 2)), false, "");
    assertEquals(2, c.qualityModifierSum(QualityModifierKind.PHYSICAL_BOXES));
  }
}
