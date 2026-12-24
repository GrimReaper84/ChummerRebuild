package de.shalorian.chummer.model.character.weapon;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.shalorian.chummer.model.character.equipment.Availability;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;

class WeaponTest {

  private static WeaponData bow() {
    return Objects.requireNonNull(WeaponDataLoader.findByName("Bogen"));
  }

  @Test
  void bowPriceAndAvailabilityFollowRating() {
    Weapon bow = new Weapon(bow(), 4);

    assertEquals(400, bow.getNuyenCost());
    assertEquals("8", bow.getAvailabilityText());
    assertEquals("Bogen (Stufe 4)", bow.getDisplayName());
  }

  @Test
  void bowRatingMustBeOneToEight() {
    WeaponData bow = bow();

    assertThrows(IllegalArgumentException.class, () -> new Weapon(bow, 0));
    assertThrows(IllegalArgumentException.class, () -> new Weapon(bow, 9));
  }

  @Test
  void weaponWithoutRatingRejectsRating() {
    WeaponData knife = new WeaponData("Test", WeaponCategory.BLADES, "–", "(STR÷2+1)K", "–", "",
        Recoil.NONE, "", null, Availability.NONE, "20", 0, "", List.of(), "SR4", "0", false);

    assertEquals("Test", new Weapon(knife).getDisplayName());
    assertEquals(20, new Weapon(knife).getNuyenCost());
    assertThrows(IllegalArgumentException.class, () -> new Weapon(knife, 1));
  }

  @Test
  void removalProblemForBuiltInWeapons() {
    WeaponData shield = Objects.requireNonNull(WeaponDataLoader.findByName("Schutzschild"));
    WeaponData unarmed = Objects.requireNonNull(WeaponDataLoader.findByName("Waffenloser Angriff"));

    assertNull(new Weapon(Objects.requireNonNull(WeaponDataLoader.findByName("Katana"))).getRemovalProblem());
    assertEquals("Kommt mit: aus Rüstung",
        new Weapon(shield, "aus Rüstung", null).getRemovalProblem());
    assertEquals("Immer vorhanden (GRW S. 188)",
        new Weapon(unarmed, Weapon.ALWAYS_AVAILABLE, null).getRemovalProblem());
  }
}
