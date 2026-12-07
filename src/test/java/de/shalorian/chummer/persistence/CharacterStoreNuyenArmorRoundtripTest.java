package de.shalorian.chummer.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.armor.Armor;
import de.shalorian.chummer.model.character.armor.ArmorDataLoader;
import de.shalorian.chummer.model.character.armor.ArmorMod;
import de.shalorian.chummer.model.character.armor.ArmorModDataLoader;
import de.shalorian.chummer.model.character.lifestyle.LifestyleLevel;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CharacterStoreNuyenArmorRoundtripTest {

  @TempDir
  File tempDir;

  private File tempFile() {
    return new File(tempDir, "charakter.json");
  }

  @Test
  void roundtripPreservesArmorAndLifestyle() throws IOException {
    Character original = new Character("Test", MetatypeDataLoader.find("Mensch"));
    original.getEquipment().addArmor(
        new Armor(Objects.requireNonNull(ArmorDataLoader.findByName("Panzerjacke"))));
    original.getEquipment().addArmor(
        new Armor(Objects.requireNonNull(ArmorDataLoader.findByName("Helm")), false));
    original.getEquipment().getMainLifestyle().setLevel(LifestyleLevel.MIDDLE);
    original.getEquipment().getMainLifestyle().setMonths(3);

    CharacterStore.save(original, tempFile());
    Character loaded = CharacterStore.load(tempFile());

    List<Armor> armor = loaded.getEquipment().getArmor();
    assertEquals(2, armor.size());
    assertEquals("Panzerjacke", armor.getFirst().getName());
    assertTrue(armor.getFirst().isEquipped());
    assertEquals("Helm", armor.get(1).getName());
    assertFalse(armor.get(1).isEquipped());
    assertEquals(LifestyleLevel.MIDDLE, loaded.getEquipment().getMainLifestyle().getLevel());
    assertEquals(3, loaded.getEquipment().getMainLifestyle().getMonths());
    assertEquals(original.getEquipment().getSpentNuyen(), loaded.getEquipment().getSpentNuyen());
  }

  @Test
  void roundtripPreservesChosenClothingPrice() throws IOException {
    Character original = new Character("Test", MetatypeDataLoader.find("Mensch"));
    original.getEquipment().addArmor(
        new Armor(Objects.requireNonNull(ArmorDataLoader.findByName("Feedback-Kleidung")), true, 1_000));

    CharacterStore.save(original, tempFile());
    Armor loaded = CharacterStore.load(tempFile()).getEquipment().getArmor().getFirst();

    assertEquals(1_000, loaded.getChosenPrice());
    assertEquals(1_500, loaded.getNuyenCost());
  }

  @Test
  void fileWithoutNodesLoadsDefaults() throws IOException {
    Files.writeString(tempFile().toPath(), "{\"name\":\"Alt\",\"metatype\":\"Mensch\"}",
        StandardCharsets.UTF_8);

    Character loaded = CharacterStore.load(tempFile());

    assertTrue(loaded.getEquipment().getArmor().isEmpty());
    assertEquals(LifestyleLevel.STREET, loaded.getEquipment().getMainLifestyle().getLevel());
    assertEquals(1, loaded.getEquipment().getMainLifestyle().getMonths());
  }

  @Test
  void unknownNamesAreSkippedOrDefaulted() throws IOException {
    Files.writeString(tempFile().toPath(), """
        {"name":"Alt","metatype":"Mensch",
         "armor":[{"name":"Gibt es nicht","equipped":true},{"name":"Helm","equipped":true}],
         "lifestyle":{"level":"UNBEKANNT","months":0}}
        """, StandardCharsets.UTF_8);

    Character loaded = CharacterStore.load(tempFile());

    assertEquals(1, loaded.getEquipment().getArmor().size());
    assertEquals(LifestyleLevel.STREET, loaded.getEquipment().getMainLifestyle().getLevel());
    assertEquals(1, loaded.getEquipment().getMainLifestyle().getMonths());
  }

  @Test
  void roundtripPreservesArmorModsWithRating() throws IOException {
    Character original = new Character("Test", MetatypeDataLoader.find("Mensch"));
    Armor fullBody = new Armor(Objects.requireNonNull(ArmorDataLoader.findByName("Ganzkörperpanzerung")));
    fullBody.install(new ArmorMod(Objects.requireNonNull(ArmorModDataLoader.findByName("Helm (Ganzkörperpanzerung)")), 0));
    fullBody.install(new ArmorMod(Objects.requireNonNull(ArmorModDataLoader.findByName("Elektrische Isolierung")), 4));
    fullBody.install(new ArmorMod(Objects.requireNonNull(ArmorModDataLoader.findByName("Schockstreifen")), 0));
    original.getEquipment().addArmor(fullBody);

    CharacterStore.save(original, tempFile());
    Armor loaded = CharacterStore.load(tempFile()).getEquipment().getArmor().getFirst();

    assertEquals(List.of("Helm (Ganzkörperpanzerung)", "Elektrische Isolierung", "Schockstreifen"),
        loaded.getMods().stream().map(ArmorMod::getName).toList());
    assertEquals(4, loaded.getMods().get(1).getRating());
    assertEquals(fullBody.getNuyenCost(), loaded.getNuyenCost());
    assertEquals(12, loaded.getBallistic());
  }

  @Test
  void unfittingSavedModIsSkipped() throws IOException {
    Files.writeString(tempFile().toPath(), """
        {"name":"Alt","metatype":"Mensch",
         "armor":[{"name":"Panzerjacke","equipped":true,
                   "mods":[{"name":"Chemische Versiegelung","rating":0},{"name":"Feuerresistenz","rating":2}]}]}
        """, StandardCharsets.UTF_8);

    Armor loaded = CharacterStore.load(tempFile()).getEquipment().getArmor().getFirst();

    assertEquals(List.of("Feuerresistenz"), loaded.getMods().stream().map(ArmorMod::getName).toList());
  }
}
