package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.creation.KarmaCreationCosts;
import de.shalorian.chummer.view.grid.RowModel;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * +/−-Modell für eine Stufe eines Kontakts oder Feindes (Connection, Loyalität, Feindschaft): 1 BP je Punkt bei der
 * Erschaffung (bei der Karma-Erschaffung 2 Karma), in der Karriere kein Karma. Mit {@code lock} ist die Zeile fest (Connection aus einer Gabe, Feinde in der Karriere):
 * + ist mit dem Grund gesperrt, − deaktiviert.
 */
class RatingModel implements RowModel {

  private final @NonNull String label;
  private final @NonNull IntSupplier getter;
  private final @NonNull IntConsumer setter;
  private final int min;
  private final int max;
  private final @Nullable String lock;

  RatingModel(@NonNull String label, @NonNull IntSupplier getter, @NonNull IntConsumer setter, int min, int max,
      @Nullable String lock) {
    this.label = label;
    this.getter = getter;
    this.setter = setter;
    this.min = min;
    this.max = max;
    this.lock = lock;
  }

  @Override
  public int value() {
    return getter.getAsInt();
  }

  @Override
  public int min() {
    return lock != null ? value() : min;
  }

  @Override
  public int max() {
    return max;
  }

  @Override
  public @Nullable String incrementProblem() {
    return lock;
  }

  @Override
  public int bpStepCost() {
    return 1;
  }

  @Override
  public @NonNull String bpDisplayText() {
    return value() >= max ? "–" : "1 BP";
  }

  @Override
  public int karmaStepCost() {
    return 0;
  }

  /** Karma-Erschaffung: 2 Karma je Punkt Connectionstufe bzw. Loyalität (RK S. 46). */
  @Override
  public int karmaCreationStepCost() {
    return KarmaCreationCosts.PER_CONTACT_POINT;
  }

  @Override
  public void increment() {
    setter.accept(value() + 1);
  }

  @Override
  public void decrement() {
    setter.accept(value() - 1);
  }

  @Override
  public @NonNull String actionLabel(int from, int to) {
    return label + " " + from + " → " + to;
  }
}
