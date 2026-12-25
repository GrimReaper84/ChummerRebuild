package de.shalorian.chummer.view.component;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class StepperStateTest {

  @Test
  void betweenTheLimitsBothDirectionsAreFree() {
    StepperState state = StepperState.of(3, 0, 6);

    assertTrue(state.canDecrease());
    assertNull(state.increaseProblem());
    assertTrue(state.isActive());
    assertNull(state.error());
  }

  @Test
  void atTheMinimumNothingIsActive() {
    StepperState state = StepperState.of(0, 0, 6);

    assertFalse(state.canDecrease());
    assertFalse(state.isActive());
    assertNull(state.increaseProblem());
  }

  @Test
  void atTheMinimumDecreasingNamesTheMinimumOrTheOwnReason() {
    assertNull(StepperState.of(3, 0, 6).decreaseProblem());
    assertEquals("Mindestwert 1 erreicht", StepperState.of(1, 1, 6).decreaseProblem());
    assertEquals("Mindestens eine Packung bleibt",
        new StepperState(10, 10, 100, null, "Mindestens eine Packung bleibt").decreaseProblem());
  }

  @Test
  void problemBlocksOnlyIncreasing() {
    StepperState state = new StepperState(3, 0, 6, "Nicht genug Karma");

    assertEquals("Nicht genug Karma", state.increaseProblem());
    assertTrue(state.canDecrease());
  }

  @Test
  void maximumIsNamedBeforeAnyOtherProblem() {
    assertEquals("Höchstwert 6 erreicht", new StepperState(6, 0, 6, "Nicht genug Karma").increaseProblem());
  }

  @Test
  void valuesOutsideTheLimitsAreInvalid() {
    StepperState above = StepperState.of(8, 0, 6);
    assertTrue(above.isInvalid());
    assertFalse(above.isActive());
    assertTrue(above.canDecrease());
    assertEquals("Höchstwert 6 überschritten", above.error());

    assertEquals("Mindestwert 1 unterschritten", StepperState.of(0, 1, 6).error());
  }

  @Test
  void swappedLimitsAreRejected() {
    assertThrows(IllegalArgumentException.class, () -> StepperState.of(1, 6, 0));
  }
}
