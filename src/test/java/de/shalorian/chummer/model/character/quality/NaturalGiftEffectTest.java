package de.shalorian.chummer.model.character.quality;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.armor.Armor;
import de.shalorian.chummer.model.character.armor.ArmorDataLoader;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.equipment.Equipment;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.weapon.Weapon;
import de.shalorian.chummer.model.character.weapon.WeaponDataLoader;
import java.util.Objects;
import org.junit.jupiter.api.Test;

/** Natürliche Panzerung, natürliche Waffen, Reichweite und Schaden aus Gaben (RK S. 118–127, ADR-080). */
class NaturalGiftEffectTest {

  private static Character ork(String... gifts) {
    return character("Ork", gifts);
  }

  private static Character human(String... gifts) {
    return character("Mensch", gifts);
  }

  private static Character character(String metatype, String... gifts) {
    Character c = new Character("Test", MetatypeDataLoader.find(metatype));
    c.getRuleOptions().setBookEnabled("RC", true);
    c.setGmMode(true);
    for (String gift : gifts) {
      c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName(gift), gift), false);
    }
    return c;
  }

  private static void wearCoat(Character c) {
    c.getEquipment().addArmor(new Armor(Objects.requireNonNull(ArmorDataLoader.findByName("Gefütterter Mantel"))));
  }

  /** Dermalablagerungen 1/1 addieren sich zur getragenen Panzerung (RK S. 118): Mantel 6/4 → 7/5. */
  @Test
  void dermalDepositsAddToWornArmor() {
    Character c = ork("Dermalablagerungen");
    wearCoat(c);
    assertEquals(7, c.getArmorBallistic());
    assertEquals(5, c.getArmorImpact());
    assertEquals("Gaben: Dermalablagerungen +1/+1", c.getNaturalArmorNote());
  }

  /** Borkenhaut: nur Stoß +2 (RK S. 120). */
  @Test
  void barkSkinAddsImpactOnly() {
    Character c = ork("Hautveränderung (Borkenhaut)");
    assertEquals(0, c.getArmorBallistic());
    assertEquals(2, c.getArmorImpact());
  }

  /**
   * Elefantenhaut 2/5 wie ein weiteres Rüstungsteil (RK S. 120, GRW S. 190): KON 3 mit Mantel 6/4 → Schutz 6/5,
   * Behinderung aus 8 (−1) und 9 (−2) = −3.
   */
  @Test
  void elephantSkinCountsLikeWornArmor() {
    Character c = human("Hautveränderung (Elefantenhaut)");
    c.getAttribute(AttributeType.BOD).setValue(3);
    wearCoat(c);
    assertEquals(6, c.getArmorBallistic());
    assertEquals(5, c.getArmorImpact());
    assertEquals(-3, c.getEquipment().getArmorEncumbrancePenalty());
  }

  /** Granithaut ohne Rüstung 3/3, mit Hinweis auf Verstärkten Panzer (GRW S. 342). */
  @Test
  void graniteSkinAlone() {
    Character c = human("Hautveränderung (Granithaut)");
    c.getAttribute(AttributeType.BOD).setValue(3);
    assertEquals(3, c.getArmorBallistic());
    assertEquals(3, c.getArmorImpact());
    assertEquals(0, c.getEquipment().getArmorEncumbrancePenalty());
    assertTrue(c.getNaturalArmorNote().contains("Verstärkter Panzer (GRW S. 342)"), c.getNaturalArmorNote());
  }

  private static Weapon natural(Character c, String name) {
    return c.getEquipment().getNaturalWeapons().stream().filter(w -> w.getName().equals(name)).findFirst()
        .orElseThrow(() -> new AssertionError(name));
  }

  /** Ork STR 5 (RK S. 119–123): Fangzähne 2K, Hörner 4K, Stachelschwanz 5K, Klauen 3K. */
  @Test
  void naturalWeaponDamageFromStrength() {
    Character c = ork("Fangzähne", "Spitze Hörner", "Funktionaler Schwanz (Stachelschwanz)", "Klauen");
    c.getAttribute(AttributeType.STR).setValue(5);
    Equipment equipment = c.getEquipment();
    assertEquals("2K", equipment.getWeaponDamageText(natural(c, "Fangzähne")));
    assertEquals("−1", equipment.getWeaponReachText(natural(c, "Fangzähne")));
    assertEquals("4K", equipment.getWeaponDamageText(natural(c, "Hörner")));
    assertEquals("5K", equipment.getWeaponDamageText(natural(c, "Stachelschwanz")));
    assertEquals("3K", equipment.getWeaponDamageText(natural(c, "Klauen")));
    // ohne gelernte Instanz „Exotische Nahkampfwaffe (Hörner)“ die Grundfertigkeit (ADR-059)
    assertEquals("Exotische Nahkampfwaffe", equipment.getWeaponSkill(natural(c, "Hörner")).getName());
    assertEquals("Waffenloser Kampf", equipment.getWeaponSkill(natural(c, "Klauen")).getName());
    assertEquals(4, equipment.getNaturalWeapons().size());
  }

  /** Ohne die Gabe gibt es die Waffe nicht mehr. */
  @Test
  void naturalWeaponDisappearsWithGift() {
    Character c = ork("Klauen");
    assertEquals(1, c.getEquipment().getNaturalWeapons().size());
    c.removeQuality(c.getQualities().stream().filter(q -> q.data().name().equals("Klauen")).findFirst().orElseThrow());
    assertTrue(c.getEquipment().getNaturalWeapons().isEmpty());
  }

  /** Knochenlanzen +2 und Dornen +1 auf jeden waffenlosen Angriff (RK S. 121/124), nicht auf Exotische Waffen. */
  @Test
  void boneLancesAndThornsRaiseUnarmedDamage() {
    Character c = ork("Klauen", "Knochenlanzen", "Spitze Hörner");
    c.getAttribute(AttributeType.STR).setValue(5);
    Equipment equipment = c.getEquipment();
    assertEquals("5K", equipment.getWeaponDamageText(natural(c, "Klauen")));
    assertEquals("5G", equipment.getWeaponDamageText(equipment.getUnarmedAttack()));
    assertEquals("4K", equipment.getWeaponDamageText(natural(c, "Hörner")));
    assertTrue(equipment.getWeaponHints(natural(c, "Klauen")).contains("Schaden mit Gaben: Knochenlanzen"));
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("Dornen")), false);
    assertEquals("6K", equipment.getWeaponDamageText(natural(c, "Klauen")));
  }

  /** Verlängerte Gliedmaßen +1 (RK S. 123) gleicht die −1 der Fangzähne aus; Kurze Arme −1 auf Klingenwaffen, Fernkampf unverändert. */
  @Test
  void reachFromGifts() {
    Character c = ork("Fangzähne", "Verlängerte Gliedmaßen");
    assertEquals("–", c.getEquipment().getWeaponReachText(natural(c, "Fangzähne")));
    assertEquals("1", c.getEquipment().getWeaponReachText(c.getEquipment().getUnarmedAttack()));

    Character shortArms = ork("Kurze Arme");
    Weapon sword = new Weapon(Objects.requireNonNull(WeaponDataLoader.findByName("Schwert")), "", null);
    assertEquals("–", shortArms.getEquipment().getWeaponReachText(sword)); // Schwert 1 − 1
    Weapon pistol = new Weapon(Objects.requireNonNull(WeaponDataLoader.findByName("Ares Predator IV")), "", null);
    assertEquals("", shortArms.getEquipment().getWeaponReachText(pistol));
  }

  /** Spucken: Säure gegen Stoßpanzerung (RK S. 118), keine Munition. */
  @Test
  void spitUsesImpactArmorWithoutAmmo() {
    Character c = ork("Ätzender Speichel");
    Weapon spit = natural(c, "Spucken");
    assertEquals("Stoß", c.getEquipment().getWeaponArmorType(spit));
    assertTrue(c.getEquipment().getAmmoCandidates(spit).isEmpty());
    assertEquals("4K", c.getEquipment().getWeaponDamageText(spit));
  }

  /** Jede natürliche Waffe einer Gabe steht als nicht kaufbarer RK-Eintrag in weapons.xml. */
  @Test
  void naturalWeaponTargetsExist() {
    QualityDataLoader.getAllQualities().values().stream()
        .flatMap(q -> q.modifiers().stream())
        .filter(m -> m.kind() == QualityModifierKind.NATURAL_WEAPON)
        .forEach(m -> {
          var data = Objects.requireNonNull(WeaponDataLoader.findByName(m.target()), m.target());
          assertTrue(data.builtIn(), m.target());
          assertEquals("RC", data.source(), m.target());
        });
  }
}
