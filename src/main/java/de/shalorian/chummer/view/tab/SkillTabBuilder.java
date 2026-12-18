package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;

/**
 * Seite „Fertigkeiten“ mit zwei Subtabs (ADR-084): {@link ActiveSkillSection} für aktive Fertigkeiten und Gruppen,
 * {@link KnowledgeSkillSection} für Wissensfertigkeiten und Sprachen.
 */
public final class SkillTabBuilder {

  private final @NonNull ActiveSkillSection activeSection;
  private final @NonNull KnowledgeSkillSection knowledgeSection;

  public SkillTabBuilder(@NonNull FlowPane toolbar, @NonNull ScrollPane skillsScroll, @NonNull VBox skillsContainer,
      @NonNull VBox knowledgeSkillsContainer, @NonNull CharacterTabHost host, @NonNull IncrementWiring wiring) {
    activeSection = new ActiveSkillSection(toolbar, skillsScroll, skillsContainer, host, wiring);
    knowledgeSection = new KnowledgeSkillSection(knowledgeSkillsContainer, host, wiring);
  }

  /** Charakter, den diese Seite anzeigt; vor dem ersten Aufbau zu setzen. */
  public void setCharacter(@NonNull Character character) {
    activeSection.setCharacter(character);
    knowledgeSection.setCharacter(character);
  }

  /** Bewertet alle Zeilen neu (Restpunkte, Karma, Grenzen, Würfelpools). */
  public void refresh() {
    activeSection.refresh();
    knowledgeSection.refresh();
  }

  public void build() {
    activeSection.build();
    knowledgeSection.build();
  }
}
