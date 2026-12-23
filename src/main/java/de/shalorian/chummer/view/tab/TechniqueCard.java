package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.initiation.Initiation;
import de.shalorian.chummer.model.character.initiation.TechniqueData;
import de.shalorian.chummer.model.character.initiation.TechniqueKind;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import de.shalorian.chummer.view.component.DataGrid;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.GridColumn;
import de.shalorian.chummer.view.component.dialog.AppDialogs;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.TechniqueSelectDialogController;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.layout.Region;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Karte „Metamagien“ bzw. „Echos“ wie in der Vorlage (ADR-093): im Kopf die freien Techniken (eine je Grad, GRW S. 232
 * bzw. 284) und „Lernen“, gesperrt mit Grund, wenn keine frei ist. Die Tabelle zeigt Technik (mehrfach gelernte Echos
 * mit Anzahl), Wirkung beim aktuellen Grad und Quelle. Entfernen gibt es nur im Spielleiter-Modus, als Korrektur mit
 * Rückfrage ({@link Initiation#forget}); sonst fehlt die Spalte. Ohne Technik steht ein leerer Zustand mit Lernknopf.
 */
final class TechniqueCard extends Card {

  private final @NonNull CharacterTabHost host;
  private final @NonNull Character character;
  private final @NonNull TechniqueKind kind;

  TechniqueCard(@NonNull CharacterTabHost host, @NonNull Character character, @NonNull TechniqueKind kind) {
    this.host = host;
    this.character = character;
    this.kind = kind;
    setKind(CardKind.SECTION);
    Initiation initiation = character.getInitiation();
    setTitle(kind.getPluralName());
    setSubtitle("frei: " + Numbers.integer(initiation.getFreeChoices()));
    setTrailing(learnButton("Lernen"));
    List<GridColumn<TechniqueData>> columns = new ArrayList<>(List.of(
        GridColumn.node(kind.getTechniqueName(), this::name),
        GridColumn.<TechniqueData>node("Wirkung", this::effect).growing(),
        GridColumn.text("Quelle", data -> data.pageReference(data.page()))));
    if (character.isGmMode()) {
      columns.add(GridColumn.node("", this::remove));
    }
    DataGrid<TechniqueData> grid = new DataGrid<>(columns).withEmptyState(new EmptyState(
        "Noch keine " + kind.getPluralName() + " gelernt", "Je Grad " + kind.getOneTechnique() + ".",
        learnButton(kind.getTechniqueName() + " lernen")));
    grid.show(initiation.getTechniques().stream().distinct().toList());
    getContent().add(grid);
  }

  /** „Lernen“ bzw. „Metamagie lernen“, gesperrt, wenn keine Technik frei ist. */
  private @NonNull AppButton learnButton(@NonNull String text) {
    AppButton button = AppButton.add(text, this::learn);
    String problem = character.getInitiation().getNoFreeChoiceProblem();
    if (problem != null) {
      button.block(problem);
    }
    return button;
  }

  private @NonNull Node name(@NonNull TechniqueData data) {
    int count = character.getInitiation().count(data);
    AppText name = AppText.body(count > 1 ? "%s (%s×)".formatted(data.name(), Numbers.integer(count)) : data.name());
    name.setMinWidth(Region.USE_PREF_SIZE);
    return name;
  }

  private @NonNull Node effect(@NonNull TechniqueData data) {
    Initiation initiation = character.getInitiation();
    AppText effect = AppText.small(data.effectText(initiation.getGrade(), initiation.count(data)));
    effect.setWrapText(true);
    return effect;
  }

  private @NonNull Node remove(@NonNull TechniqueData data) {
    return AppButton.icon(FontAwesomeSolid.TRASH, data.name() + " entfernen", () -> confirmRemove(data)).compact();
  }

  /** Öffnet die Auswahl und lernt die Technik (kein Karma, die Wahl gehört zum Grad). */
  private void learn() {
    Initiation initiation = character.getInitiation();
    String noChoice = initiation.getNoFreeChoiceProblem();
    if (noChoice != null) {
      host.services().warn(kind.getTechniqueName() + " lernen", noChoice);
      return;
    }
    try {
      DialogHandle dialog = host.services().openDialog("TechniqueSelectDialog.fxml",
          kind.getTechniqueName() + " lernen");
      TechniqueSelectDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCharacter(character);
      dialog.stage().showAndWait();
      ctrl.getResult().ifPresent(technique -> {
        initiation.learn(technique);
        host.onInitiationChanged();
      });
    } catch (IOException _) {
      host.services().showDialogLoadError();
    }
  }

  /** Entfernt ein Vorkommen der Technik nach Rückfrage; nur im Spielleiter-Modus (die Spalte gibt es sonst nicht). */
  private void confirmRemove(@NonNull TechniqueData data) {
    Initiation initiation = character.getInitiation();
    String problem = initiation.getForgetProblem();
    if (problem != null) {
      host.services().warn(kind.getTechniqueName() + " entfernen", problem);
      return;
    }
    String text = "%s wird entfernt; der Platz wird wieder frei.".formatted(data.name());
    if (!AppDialogs.confirmDanger(host.services().owner(), kind.getTechniqueName() + " entfernen?", text,
        kind.getTechniqueName() + " entfernen")) {
      return;
    }
    initiation.forget(data);
    host.onInitiationChanged();
  }
}
