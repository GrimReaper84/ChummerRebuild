package de.shalorian.chummer.view.component;

import org.jspecify.annotations.Nullable;

/**
 * Bereich, der Sperrgründe seiner Knöpfe selbst anzeigt. In Dialogen würde das Hinweis-Popup unten rechts die Knöpfe
 * verdecken, deshalb übernimmt dort der Dialograhmen.
 */
public interface ProblemDisplay {

  /** Zeigt {@code problem} als Satz; {@code null} nimmt ihn zurück. */
  void showProblem(@Nullable String problem);
}
