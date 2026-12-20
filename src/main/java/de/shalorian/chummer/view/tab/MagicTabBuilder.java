package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.spirit.SpiritKind;
import de.shalorian.chummer.view.component.AdaptiveGrid;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Seite Magie (nur für Zauberer und Magieradepten sichtbar; das entscheidet der Charakterbogen): Kopfleiste mit
 * Tradition und Entzug ({@link MagicHeader}), Zauber als Liste mit Einzelheiten ({@link SpellCard}), Geister
 * ({@link SpiritCard}), darunter Foki ({@link FociCard}) und situative Würfelpools ({@link SituationalPoolCard}), auf
 * breiter Seite nebeneinander.
 */
public final class MagicTabBuilder {

  private static final double CARD_GAP = 16;

  private final @NonNull VBox magicContainer;
  private final @NonNull CharacterTabHost host;
  private @Nullable Character character;
  private @Nullable MagicHeader header;
  private @Nullable SpellCard spellCard;
  private @Nullable SpiritCard spiritCard;
  private @Nullable FociCard fociCard;
  private @Nullable SituationalPoolCard poolCard;

  public MagicTabBuilder(@NonNull VBox magicContainer, @NonNull CharacterTabHost host) {
    this.magicContainer = magicContainer;
    this.host = host;
  }

  /** Charakter, den dieser Tab anzeigt; vor dem ersten Aufbau zu setzen. */
  public void setCharacter(@NonNull Character character) {
    this.character = character;
  }

  /**
   * Zieht alle Karten nach, damit Willenskraft, Charisma, Magie, Fertigkeiten und Hinweise nach Änderungen auf anderen
   * Seiten stimmen; Auswahl, Filter und aufgeklappte Geister bleiben.
   */
  public void refresh() {
    if (header != null) {
      header.refresh();
    }
    if (spellCard != null) {
      spellCard.refresh();
    }
    if (spiritCard != null) {
      spiritCard.refresh();
    }
    if (fociCard != null) {
      fociCard.refresh();
    }
    if (poolCard != null) {
      poolCard.refresh();
    }
  }

  /** Baut die Seite für den gesetzten Charakter neu auf. */
  public void build() {
    Character ch = this.character;
    if (ch == null) {
      return;
    }
    MagicHeader newHeader = new MagicHeader(ch, this::refresh);
    SpellCard spells = new SpellCard(host, ch, this::summaryChanged);
    SpiritCard spirits = new SpiritCard(SpiritKind.SPIRIT, host, ch, this::summaryChanged);
    FociCard foci = new FociCard(ch);
    SituationalPoolCard pools = new SituationalPoolCard(ch);
    header = newHeader;
    spellCard = spells;
    spiritCard = spirits;
    fociCard = foci;
    poolCard = pools;
    magicContainer.setSpacing(CARD_GAP);
    magicContainer.getChildren().setAll(newHeader, spells, spirits, new AdaptiveGrid(380, 2, foci, pools));
  }

  /** Zauber oder Geister haben sich geändert: die Zusammenfassung im Kopf nachziehen. */
  private void summaryChanged() {
    if (header != null) {
      header.refresh();
    }
  }
}
