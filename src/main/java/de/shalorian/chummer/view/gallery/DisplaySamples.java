package de.shalorian.chummer.view.gallery;

import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Badge;
import de.shalorian.chummer.view.component.Banner;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.ChangeRow;
import de.shalorian.chummer.view.component.EmptyState;
import de.shalorian.chummer.view.component.Tone;
import java.util.List;
import javafx.scene.Node;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/** Muster der Anzeige-Bausteine: Texte, Karten, Etiketten, Hinweise. */
final class DisplaySamples {

  private DisplaySamples() {
  }

  static @NonNull List<Node> sections() {
    return List.of(
        GallerySupport.section("Texte", texts()),
        GallerySupport.section("Etiketten", GallerySupport.row(
            new Badge("GRW S. n", Tone.NEUTRAL), new Badge("4K / 0 PB", Tone.ACCENT),
            new Badge("Verf. 12V", Tone.WARNING), new Badge("Verf. 20V", Tone.ERROR))),
        GallerySupport.section("Karten", GallerySupport.row(flatCard(), detailCard())),
        GallerySupport.section("Hinweise im Inhalt", banners()),
        GallerySupport.section("Leerer Bereich", Card.flat("", new EmptyState("Noch keine Waffen",
            "Gekaufte Waffen erscheinen hier.", AppButton.add("Waffe hinzufügen", GallerySupport::nothing)))));
  }

  private static @NonNull Node texts() {
    return new VBox(8,
        AppText.pageTitle("Seitentitel"),
        AppText.headline("Überschrift"),
        AppText.section("Abschnitt"),
        AppText.title("Kartentitel"),
        AppText.body("Normaler Text für Beschreibungen und Erklärungen."),
        AppText.small("Nebensächliches, z.B. ein Untertitel"),
        AppText.overline("Beschriftung"),
        AppText.number(Numbers.nuyen(12400) + "  " + Numbers.essence(6) + "  " + Numbers.signed(-2)),
        AppText.numberSmall(Numbers.nuyen(12400) + "  " + Numbers.NO_VALUE));
  }

  private static @NonNull Node flatCard() {
    Card card = Card.flat("Initiative",
            new ChangeRow("Körperlich", "", "6 / 1 ID", Tone.NEUTRAL),
            new ChangeRow("Astral", "", "5 / 3 ID", Tone.ACCENT))
        .withTrailing(AppText.small("Verletzung " + Numbers.signed(-1)).withTone(Tone.WARNING));
    card.setPrefWidth(320);
    return card;
  }

  private static @NonNull Node detailCard() {
    Card card = Card.detail("Muster-Pistole", "Leichte Pistole · " + Numbers.nuyen(2500),
            AppText.body("Halbautomatisch, mit Schalldämpfer."),
            new ChangeRow("Nuyen", Numbers.nuyen(12400), Numbers.nuyen(1400), Tone.ACCENT),
            new ChangeRow("Essenz", Numbers.essence(1), Numbers.essence(-0.5), Tone.ERROR))
        .withTrailing(new Badge("4K / 0 PB", Tone.ACCENT))
        .withActions(AppButton.secondary("Einbauen", GallerySupport::nothing).compact(),
            AppButton.danger("Entfernen", GallerySupport::nothing).compact());
    card.setPrefWidth(384);
    return card;
  }

  private static @NonNull Node banners() {
    return new VBox(8,
        Banner.info("Die Fertigkeitsgruppe ist noch gekoppelt."),
        Banner.warning("Die Verfügbarkeit liegt über 12.")
            .withAction(AppButton.secondary("Anzeigen", GallerySupport::nothing)),
        Banner.error("Das Nuyen-Budget reicht nicht."));
  }
}
