package de.shalorian.chummer.view.tab;

import static de.shalorian.chummer.view.tab.LifestyleParts.blocked;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.model.character.lifestyle.LifestylePoints;
import de.shalorian.chummer.model.character.lifestyle.LifestyleQualityData;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.GridColumn;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Karte „Lebensstilgaben“ des erweiterten Lebensstils (RK S. 169–172): je Gabe bzw. Handicap Name mit Seite und
 * Wirkung, LP und Entfernen; „Hinzufügen“ öffnet die Auswahl mit Sperrgründen. In der Karriere ändert das nur den
 * {@link LifestyleDraft}; am Ende der Karte stehen dessen Summe und „Lebensstil ändern“ (bucht den ersten Monat bzw.
 * den Aufpreis), weil sie Kategorien und Gaben zusammen betreffen.
 */
final class LifestyleQualityCard extends Card {

  private static final String NO_CHANGE = "Noch nichts geändert";

  private final @NonNull Lifestyle lifestyle;
  private final @NonNull LifestyleActions actions;
  private final @Nullable LifestyleDraft draft;
  private final @NonNull List<Runnable> refreshers;
  private final @Nullable String lock;
  private final @NonNull DataGrid<LifestyleQualityData> grid;

  /**
   * @param draft      Entwurf der Karriere, {@code null} bei der Erschaffung
   * @param refreshers ziehen LP und Summe nach, wenn sich der Entwurf ändert (auch durch die Kategorien)
   */
  LifestyleQualityCard(@NonNull Character character, @NonNull Lifestyle lifestyle, @NonNull LifestyleActions actions,
      @Nullable LifestyleDraft draft, @NonNull List<Runnable> refreshers) {
    this.lifestyle = lifestyle;
    this.actions = actions;
    this.draft = draft;
    this.refreshers = refreshers;
    this.lock = character.getLifestyleLockReason(lifestyle);
    setKind(CardKind.SECTION);
    setTitle("Lebensstilgaben");
    setTrailing(blocked(AppButton.add("Hinzufügen", () -> actions.chooseQuality(lifestyle, draft, this::draftChanged)),
        lock));
    grid = new DataGrid<>(List.of(
        GridColumn.<LifestyleQualityData>node("Gabe oder Handicap", LifestyleQualityCard::name).growing(),
        GridColumn.number("LP", quality -> Numbers.signed(quality.points())),
        GridColumn.node("", this::remove)))
        .withEmptyState(new EmptyState("Keine Lebensstilgaben",
            "Gaben erhöhen die LP und damit die Kosten, Handicaps senken sie (RK S. 169).", null));
    grid.show(qualities());
    getContent().add(grid);
    if (draft != null) {
      addChange(draft);
    }
  }

  /** Summe des Entwurfs und „Lebensstil ändern“ (gesperrt, solange nichts geändert ist). */
  private void addChange(@NonNull LifestyleDraft changes) {
    AppText sum = AppText.small("");
    AppButton change = AppButton.secondary("Lebensstil ändern", () -> actions.changeAdvanced(lifestyle, changes));
    Runnable refresh = () -> {
      int points = changes.points();
      int surcharge = changes.upgrade().surcharge();
      String level = LifestylePoints.levelFor(points).getDisplayName();
      String extra = surcharge > 0 ? ", Aufpreis " + Numbers.nuyen(surcharge) : "";
      sum.setText(lifestyle.isPermanent()
          ? "Neu: %s LP (%s)%s".formatted(Numbers.integer(points), level, extra)
          : "Neu: %s LP = %s im Monat (%s)%s".formatted(Numbers.integer(points), Numbers.nuyen(changes.monthlyCost()),
              level, extra));
      if (changes.isUnchanged()) {
        change.block(NO_CHANGE);
      } else {
        change.unblock();
      }
    };
    refreshers.add(refresh);
    refresh.run();
    getActions().addAll(sum, change);
  }


  private @NonNull List<LifestyleQualityData> qualities() {
    return draft != null ? draft.qualities() : lifestyle.getQualities();
  }

  /** Nach einer Änderung des Entwurfs: Zeilen neu, Summe nach. */
  private void draftChanged() {
    grid.show(qualities());
    refreshers.forEach(Runnable::run);
  }

  private static @NonNull Node name(@NonNull LifestyleQualityData quality) {
    return new VBox(AppText.body(quality.name()),
        AppText.small(quality.pageReference(quality.page()) + " · " + quality.note()));
  }

  private @NonNull Node remove(@NonNull LifestyleQualityData quality) {
    return blocked(AppButton.icon(FontAwesomeSolid.TRASH, quality.name() + " entfernen", () -> {
      if (draft == null) {
        actions.removeQuality(lifestyle, quality);
      } else {
        draft.removeQuality(quality);
        draftChanged();
      }
    }).compact(), lock);
  }
}
