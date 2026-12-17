package de.shalorian.chummer.view.gallery;

import de.shalorian.chummer.view.grid.RowModel;
import org.jspecify.annotations.NonNull;

/** Erfundene Fertigkeit für den Stepper mit Kosten. */
final class SampleRating implements RowModel {

  private static final int BP_PER_STEP = 4;

  private int rating = 1;

  @Override
  public int value() {
    return rating;
  }

  @Override
  public int min() {
    return 0;
  }

  @Override
  public int max() {
    return 6;
  }

  @Override
  public int bpStepCost() {
    return BP_PER_STEP;
  }

  @Override
  public @NonNull String bpDisplayText() {
    return rating * BP_PER_STEP + " BP";
  }

  @Override
  public int karmaStepCost() {
    return (rating + 1) * 2;
  }

  @Override
  public void increment() {
    rating++;
  }

  @Override
  public void decrement() {
    rating--;
  }

  @Override
  public @NonNull String actionLabel(int from, int to) {
    return "Muster %d → %d".formatted(from, to);
  }
}
