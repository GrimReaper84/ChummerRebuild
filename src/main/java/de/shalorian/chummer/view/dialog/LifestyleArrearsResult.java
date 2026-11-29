package de.shalorian.chummer.view.dialog;

import de.shalorian.chummer.model.character.lifestyle.LifestyleArrears;
import de.shalorian.chummer.model.character.lifestyle.LifestyleCategory;
import de.shalorian.chummer.model.character.lifestyle.LifestyleGrade;
import java.util.Map;
import org.jspecify.annotations.NonNull;

/**
 * Ergebnis des Verzugsdialogs (RK S. 168): Rechnung, Erfolge der Spielleitung und die gesenkten Kategorien.
 *
 * @param arrears   bezahlte und unbezahlte LP, Würfel, neue Schuld
 * @param successes Erfolge des Wurfs (5 und 6)
 * @param targets   gesenkte Kategorien mit ihrer neuen Stufe
 */
public record LifestyleArrearsResult(@NonNull LifestyleArrears arrears, int successes,
    @NonNull Map<LifestyleCategory, LifestyleGrade> targets) {

  public LifestyleArrearsResult {
    targets = Map.copyOf(targets);
  }
}
