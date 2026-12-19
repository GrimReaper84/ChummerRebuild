package de.shalorian.chummer.model.character.contact;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.quality.QualityDataLoader;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Feinde und Handicap Feind (RK S. 110, 140). */
class EnemyTest {

  private Character c;

  @BeforeEach
  void setUp() {
    c = new Character("Test", MetatypeDataLoader.find("Mensch"));
  }

  private Enemy enemy(int connection, int enmity) {
    Enemy enemy = c.addEnemy("Feind " + c.getEnemies().size(), null);
    enemy.getConnection().setConnection(connection);
    enemy.setEnmity(enmity);
    return enemy;
  }

  /** RK S. 110: Bonus = Connection + Feindschaftsstufe, zählt gegen 35 GP Handicaps und bringt BP. */
  @Test
  void bonusCountsAsHandicap() {
    int before = c.getRemainingBP();
    enemy(3, 4);
    assertEquals(7, c.getEnemyBonus());
    assertEquals(7, c.getNegativeQualityBP());
    assertEquals(before + 7, c.getRemainingBP());
  }

  /** RK S. 110: höchstens 25 GP; je Feind +1 Schlechter Ruf. */
  @Test
  void capAndNotoriety() {
    enemy(6, 6);
    enemy(6, 6);
    enemy(3, 3);
    assertEquals(25, c.getEnemyBonus());
    assertEquals(3, c.getNotoriety().value());
    assertTrue(c.getNotoriety().breakdown().contains("Feinde +3"));
  }

  /** Gruppenmodifikatoren zählen mit (RK S. 140). */
  @Test
  void groupEnemy() {
    Enemy gang = enemy(2, 2);
    gang.getConnection().setKind(ContactKind.GROUP);
    gang.getConnection().setModifier(GroupModifier.MEMBERS, 2);
    assertEquals(6, c.getEnemyBonus());
  }

  /** In der Karriere frei, auch über der Grenze der Erschaffung (ADR-086). */
  @Test
  void changeProblems() {
    assertNull(c.getEnemyChangeProblem(2));
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("Unglück")), false);
    enemy(6, 6);
    assertEquals("Höchstens 35 BP aus Handicaps bei der Erschaffung", c.getEnemyChangeProblem(4));
    c.setCreated(true);
    assertNull(c.getEnemyChangeProblem(0));
    assertNull(c.getEnemyChangeProblem(4));
  }

  @Test
  void limitOf35Handicaps() {
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("Unglück")), false);
    enemy(6, 6);
    assertEquals(32, c.getNegativeQualityBP());
    assertNull(c.getEnemyChangeProblem(3));
    assertEquals("Höchstens 35 BP aus Handicaps bei der Erschaffung", c.getEnemyChangeProblem(4));
    assertEquals("Höchstens 35 BP aus Handicaps bei der Erschaffung",
        c.getQualityBlockReason(Objects.requireNonNull(QualityDataLoader.findByName("Gezeichnet")), false));
  }
}
