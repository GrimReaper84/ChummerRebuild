package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.CharacterBiography;
import de.shalorian.chummer.model.character.PortraitImage;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.FormField;
import de.shalorian.chummer.view.component.ImageFrame;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Seite „Biografie“: Portrait, Aussehen, Spielerdaten, Hintergrund und Notizen (Spielnotizen nur im Karrieremodus). Jede
 * Eingabe schreibt sofort in {@link CharacterBiography}, ohne Trimmen oder Prüfung.
 */
public final class BiographyTabBuilder {

  /** Kantenlänge der Portrait-Vorschau in Pixeln. */
  private static final int PORTRAIT_PREVIEW = 200;
  private static final int CARD_GAP = 16;

  private final @NonNull VBox biographyContainer;
  private final @NonNull CharacterTabHost host;
  private final @NonNull ImageFrame portrait = new ImageFrame(PORTRAIT_PREVIEW, "Kein Portrait");
  private final @NonNull AppButton removePortrait = AppButton.danger("Entfernen", this::removePortrait)
      .withHint("Portrait entfernen");
  private @Nullable Character character;

  public BiographyTabBuilder(@NonNull VBox biographyContainer, @NonNull CharacterTabHost host) {
    this.biographyContainer = biographyContainer;
    this.host = host;
  }

  /** Charakter, den dieser Tab anzeigt; vor dem ersten Aufbau zu setzen. */
  public void setCharacter(@NonNull Character character) {
    this.character = character;
  }

  public void build() {
    Character ch = this.character;
    if (ch == null) {
      return;
    }
    CharacterBiography bio = ch.getBiography();
    Card identity = identityCard(ch, bio);
    HBox.setHgrow(identity, Priority.ALWAYS);
    biographyContainer.setSpacing(CARD_GAP);
    biographyContainer.getChildren().setAll(
        new HBox(CARD_GAP, portraitCard(bio), identity),
        new AdaptiveGrid(320, 2, backgroundCard(bio), notesCard(bio, ch.isCreated())));
  }

  /**
   * Portrait mit „Bild wählen“ und „Entfernen“ (ADR-059): das Bild wird beim Einlesen auf {@value
   * PortraitImage#MAX_SIDE} Pixel verkleinert und als PNG im Charakter gespeichert.
   */
  private @NonNull Card portraitCard(@NonNull CharacterBiography bio) {
    AppButton choose = AppButton.secondary("Bild wählen", () -> choosePortrait(bio))
        .withIcon(FontAwesomeSolid.IMAGE).withHint("Portrait aus einer Bilddatei laden");
    choose.setMaxWidth(Double.MAX_VALUE);
    removePortrait.setMaxWidth(Double.MAX_VALUE);
    showPortrait(bio);
    Card card = Card.flat("Portrait", portrait, choose, removePortrait);
    card.setMinWidth(Region.USE_PREF_SIZE);
    return card;
  }

  private void showPortrait(@NonNull CharacterBiography bio) {
    byte[] png = bio.getPortrait();
    if (png == null) {
      portrait.setImage(null);
      removePortrait.block("Kein Portrait vorhanden");
    } else {
      portrait.setImage(new Image(new ByteArrayInputStream(png)));
      removePortrait.unblock();
    }
  }

  private void removePortrait() {
    if (character != null) {
      character.getBiography().setPortrait(null);
      showPortrait(character.getBiography());
    }
  }

  private void choosePortrait(@NonNull CharacterBiography bio) {
    FileChooser chooser = new FileChooser();
    chooser.setTitle("Portrait wählen");
    chooser.getExtensionFilters().add(
        new FileChooser.ExtensionFilter("Bilder", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
    File file = chooser.showOpenDialog(biographyContainer.getScene().getWindow());
    if (file == null) {
      return;
    }
    try {
      bio.setPortrait(PortraitImage.toStoredPng(Files.readAllBytes(file.toPath())));
      showPortrait(bio);
    } catch (IOException _) {
      host.services().warn("Portrait", "Das Bild ließ sich nicht lesen. Möglich sind PNG, JPG, GIF und BMP.");
    }
  }

  /**
   * „Name“ gehört zum {@link Character}, nicht zur Biografie; seine Änderung meldet {@link
   * CharacterTabHost#onNameChanged()}, damit der Name im Kopf mitläuft.
   */
  private @NonNull Card identityCard(@NonNull Character character, @NonNull CharacterBiography bio) {
    return Card.section("Aussehen & Identität",
        new AdaptiveGrid(90, 4,
            textField("Alias", bio::getAlias, bio::setAlias),
            textField("Geschlecht", bio::getSex, bio::setSex),
            textField("Alter", bio::getAge, bio::setAge),
            textField("Haut", bio::getSkin, bio::setSkin),
            textField("Größe", bio::getHeight, bio::setHeight),
            textField("Gewicht", bio::getWeight, bio::setWeight),
            textField("Augen", bio::getEyes, bio::setEyes),
            textField("Haare", bio::getHair, bio::setHair)),
        new Separator(),
        AppText.title("Spieler"),
        new AdaptiveGrid(160, 2,
            textField("Name", character::getName, name -> {
              character.setName(name);
              host.onNameChanged();
            }),
            textField("Spielername", bio::getPlayerName, bio::setPlayerName)));
  }

  private static @NonNull Card backgroundCard(@NonNull CharacterBiography bio) {
    return Card.section("Hintergrund & Konzept",
        textArea("Beschreibung", 3, bio::getDescription, bio::setDescription),
        textArea("Hintergrund", 5, bio::getBackground, bio::setBackground),
        textArea("Konzept", 3, bio::getConcept, bio::setConcept));
  }

  private static @NonNull Card notesCard(@NonNull CharacterBiography bio, boolean career) {
    Card card = Card.section("Notizen", textArea("Notizen", 6, bio::getNotes, bio::setNotes));
    if (career) {
      card.getContent().add(textArea("Spielnotizen", 6, bio::getGameNotes, bio::setGameNotes));
    }
    return card;
  }

  private static @NonNull FormField textField(@NonNull String label, @NonNull Supplier<String> getter,
      @NonNull Consumer<String> setter) {
    return bound(label, new TextField(), getter, setter);
  }

  private static @NonNull FormField textArea(@NonNull String label, int rows, @NonNull Supplier<String> getter,
      @NonNull Consumer<String> setter) {
    TextArea area = new TextArea();
    area.setPrefRowCount(rows);
    area.setWrapText(true);
    return bound(label, area, getter, setter);
  }

  private static @NonNull FormField bound(@NonNull String label, @NonNull TextInputControl input,
      @NonNull Supplier<String> getter, @NonNull Consumer<String> setter) {
    input.setText(getter.get());
    input.textProperty().addListener((_, _, text) -> setter.accept(text));
    return new FormField(label, input);
  }
}
