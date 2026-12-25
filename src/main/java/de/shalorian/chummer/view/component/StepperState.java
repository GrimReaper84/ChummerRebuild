package de.shalorian.chummer.view.component;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Zustand eines {@link Stepper}: Wert, Grenzen, der Grund, aus dem „+“ trotz Luft nach oben gesperrt ist, und auf
 * Wunsch ein eigener Grund für „−“ am Mindestwert.
 *
 * @param problem    Sperrgrund für „+“ als Stichpunkt, z.B. „Nicht genug Karma“, oder {@code null}
 * @param minimumWhy Grund für „−“ am Mindestwert, z.B. „Mindestens eine Packung bleibt“; {@code null} nennt den
 *                   Mindestwert
 */
public record StepperState(int value, int min, int max, @Nullable String problem, @Nullable String minimumWhy) {

  public StepperState {
    if (min > max) {
      throw new IllegalArgumentException("Mindestwert %d über Höchstwert %d".formatted(min, max));
    }
  }

  public StepperState(int value, int min, int max, @Nullable String problem) {
    this(value, min, max, problem, null);
  }

  public static @NonNull StepperState of(int value, int min, int max) {
    return new StepperState(value, min, max, null);
  }

  public boolean canDecrease() {
    return value > min;
  }

  /** Warum „−“ gesperrt ist, oder {@code null}: am Mindestwert der eigene Grund, sonst der Mindestwert selbst. */
  public @Nullable String decreaseProblem() {
    if (canDecrease()) {
      return null;
    }
    return minimumWhy != null ? minimumWhy : "Mindestwert %d erreicht".formatted(min);
  }

  /** Warum „+“ gesperrt ist, oder {@code null}; der Höchstwert geht vor, weil ihn kein Guthaben ändert. */
  public @Nullable String increaseProblem() {
    return value >= max ? "Höchstwert %d erreicht".formatted(max) : problem;
  }

  /** Über dem Mindestwert, also vom Nutzer gesteigert. */
  public boolean isActive() {
    return value > min && !isInvalid();
  }

  public boolean isInvalid() {
    return value < min || value > max;
  }

  /** Fehlertext neben einem ungültigen Wert, sonst {@code null}. */
  public @Nullable String error() {
    if (value > max) {
      return "Höchstwert %d überschritten".formatted(max);
    }
    return value < min ? "Mindestwert %d unterschritten".formatted(min) : null;
  }
}
