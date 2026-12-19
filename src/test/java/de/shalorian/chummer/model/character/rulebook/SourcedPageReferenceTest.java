package de.shalorian.chummer.model.character.rulebook;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SourcedPageReferenceTest {

  private static Sourced from(String code) {
    return () -> code;
  }

  @Test
  void coreRulebookIsGrw() {
    assertEquals("GRW S. 118", from("SR4").pageReference(118));
    assertEquals("GRW S. 118", from("").pageReference(118));
  }

  @Test
  void runnerCompendiumIsRk() {
    assertEquals("RK S. 110", from("RC").pageReference(110));
  }

  @Test
  void unknownBookKeepsItsCode() {
    assertEquals("XY S. 5", from("XY").pageReference(5));
  }

  @Test
  void noPageGivesNothing() {
    assertEquals("", from("RC").pageReference(0));
  }
}
