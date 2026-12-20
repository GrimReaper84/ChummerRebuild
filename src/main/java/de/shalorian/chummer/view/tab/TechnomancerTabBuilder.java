package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.spirit.SpiritKind;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Seite „Technomancer“ (nur bei Resonanz sichtbar) wie die Vorlage (ADR-092): Kopfleiste mit Schwund-Widerstand und
 * Zusammenfassung, Karten „Lebende Persona“, „Komplexe Formen“ und „Sprites“. Ob die Seite angezeigt wird, entscheidet
 * der Charakterbogen.
 */
public final class TechnomancerTabBuilder {

  private static final int CARD_GAP = 16;

  private final @NonNull VBox technomancerContainer;
  private final @NonNull CharacterTabHost host;
  private final @NonNull IncrementWiring wiring;
  private @Nullable Character character;
  private @Nullable TechnomancerHeader header;
  private @Nullable LivingPersonaCard personaCard;
  private @Nullable ComplexFormCard complexFormCard;
  private @Nullable SpiritCard spriteCard;

  public TechnomancerTabBuilder(@NonNull VBox technomancerContainer, @NonNull CharacterTabHost host,
      @NonNull IncrementWiring wiring) {
    this.technomancerContainer = technomancerContainer;
    this.host = host;
    this.wiring = wiring;
  }

  /** Charakter, den dieser Tab anzeigt; vor dem ersten Aufbau zu setzen. */
  public void setCharacter(@NonNull Character character) {
    this.character = character;
  }

  /** Zieht alle Karten nach (Attribute, Resonanz, Karma, Sprites). */
  public void refresh() {
    if (personaCard != null) {
      personaCard.refresh();
    }
    if (complexFormCard != null) {
      complexFormCard.refresh();
    }
    if (spriteCard != null) {
      spriteCard.refresh();
    }
    summaryChanged();
  }

  public void build() {
    Character ch = this.character;
    if (ch == null) {
      return;
    }
    TechnomancerHeader newHeader = new TechnomancerHeader(ch);
    LivingPersonaCard persona = new LivingPersonaCard(ch);
    ComplexFormCard forms = new ComplexFormCard(host, ch, wiring, this::summaryChanged);
    SpiritCard sprites = new SpiritCard(SpiritKind.SPRITE, host, ch, this::summaryChanged);
    header = newHeader;
    personaCard = persona;
    complexFormCard = forms;
    spriteCard = sprites;
    technomancerContainer.setSpacing(CARD_GAP);
    technomancerContainer.getChildren().setAll(newHeader, persona, forms, sprites);
  }

  /** Zahl der Komplexen Formen und der registrierten Sprites im Kopf nachziehen. */
  private void summaryChanged() {
    if (header != null) {
      header.refresh();
    }
  }
}
