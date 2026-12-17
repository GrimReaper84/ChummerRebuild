package de.shalorian.chummer.view.component.dialog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.Test;

class SelectionModelTest {

  private static final List<String> OPTIONS = List.of("Alpha", "Beta", "Gamma", "Delta");

  private static SelectionModel<String> model(int limit) {
    return new SelectionModel<>(OPTIONS, limit, option -> "Delta".equals(option) ? "Schon gewählt" : null);
  }

  @Test
  void singleChoiceReplacesThePreviousOne() {
    SelectionModel<String> model = model(1);
    model.toggle("Alpha");
    model.toggle("Beta");

    assertEquals(new Selection<>(List.of("Beta"), null), model.result());
  }

  @Test
  void singleChoiceStaysWhenClickedAgain() {
    SelectionModel<String> model = model(1);
    model.toggle("Alpha");
    model.toggle("Alpha");

    assertTrue(model.isChosen("Alpha"));
  }

  @Test
  void multipleChoiceKeepsOrderAndCanBeUndone() {
    SelectionModel<String> model = model(3);
    model.toggle("Gamma");
    model.toggle("Alpha");
    model.toggle("Beta");
    model.toggle("Alpha");

    assertEquals(List.of("Gamma", "Beta"), model.result().options());
  }

  @Test
  void limitIsNamedAndNothingChanges() {
    SelectionModel<String> model = model(2);
    model.toggle("Alpha");
    model.toggle("Beta");

    assertEquals("Höchstens 2 wählbar", model.toggle("Gamma"));
    assertFalse(model.isChosen("Gamma"));
    assertNull(model.toggle("Beta"));
  }

  @Test
  void blockedOptionGivesItsReason() {
    SelectionModel<String> model = model(1);
    model.toggle("Alpha");

    assertEquals("Schon gewählt", model.toggle("Delta"));
    assertTrue(model.isChosen("Alpha"));
  }

  @Test
  void customEntryAndSingleChoiceExcludeEachOther() {
    SelectionModel<String> model = model(1);
    model.toggle("Alpha");
    model.setCustom("  Eigenes  ");
    assertEquals(new Selection<>(List.<String>of(), "Eigenes"), model.result());

    model.toggle("Beta");
    assertEquals(new Selection<>(List.of("Beta"), null), model.result());
  }

  @Test
  void clearingTheCustomEntryKeepsTheChoice() {
    SelectionModel<String> model = model(1);
    model.toggle("Alpha");
    model.setCustom("");

    assertEquals(List.of("Alpha"), model.result().options());
  }

  @Test
  void customEntryCountsTowardsTheLimit() {
    SelectionModel<String> model = model(2);
    model.toggle("Alpha");
    assertNull(model.setCustom("Eigenes"));
    assertEquals("Höchstens 2 wählbar", model.toggle("Beta"));
    assertNull(model.setCustom("Eigenes geändert"));

    model.setCustom("");
    model.toggle("Beta");
    assertEquals("Höchstens 2 wählbar", model.setCustom("Eigenes"));
    assertEquals(2, model.count());
  }

  @Test
  void blockedOptionsStayVisibleInTheSearch() {
    assertEquals(OPTIONS, model(1).matching("", Function.identity()));
    assertEquals(List.of("Delta"), model(1).matching("delt", Function.identity()));
  }

  @Test
  void limitBelowOneIsRejected() {
    assertThrows(IllegalArgumentException.class, () -> model(0));
  }
}
