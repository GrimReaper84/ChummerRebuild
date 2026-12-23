package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.initiation.Initiation;
import de.shalorian.chummer.model.character.initiation.TechniqueKind;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.Banner;
import de.shalorian.chummer.view.component.Card;
import de.shalorian.chummer.view.component.CardKind;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Karte mit dem Initiations- bzw. Wandlungsgrad (ADR-093): im Kopf Grad, wirksames Maximum und Kosten des nächsten
 * Grades (10 + neuer Grad × 3 Karma, GRW S. 232 bzw. 284) und „Grad steigern“, darunter was der Grad öffnet und
 * bringt (S. 233 bzw. 284). „Grad steigern“ ist mit Grund gesperrt (Erschaffung, S. 112; Grad über dem Attribut;
 * Drake ohne magische Gabe); fehlendes Karma meldet der Klick. Banner nennen die Erschaffung und einen Grad über dem
 * wirksamen Attribut.
 */
final class InitiationGradeCard extends Card {

  private final @NonNull CharacterTabHost host;
  private final @NonNull Character character;
  private final @NonNull TechniqueKind kind;

  InitiationGradeCard(@NonNull CharacterTabHost host, @NonNull Character character, @NonNull TechniqueKind kind) {
    this.host = host;
    this.character = character;
    this.kind = kind;
    setKind(CardKind.SECTION);
    Initiation initiation = character.getInitiation();
    setTitle(kind.getGradeName() + " " + Numbers.integer(initiation.getGrade()));
    setSubtitle("%s-Maximum %s · Nächster Grad: %s Karma".formatted(kind.getAttributeName(),
        Numbers.integer(character.getEffectiveMagicOrResonanceMax()),
        Numbers.integer(initiation.getNextGradeKarmaCost())));
    AppButton raise = AppButton.add("Grad steigern", this::raise).withIcon(FontAwesomeSolid.ARROW_UP);
    String problem = initiation.getRaiseProblem();
    if (problem != null) {
      raise.block(problem);
    }
    setTrailing(raise);
    // vor dem ersten Grad als Aussicht, damit es nicht klingt, als bestünde der Zugang schon
    String access = initiation.getGrade() > 0 ? kind.getAccessHint() : kind.getFirstGradeAccessHint();
    AppText rule = AppText.small(access + ". " + kind.getGradeRule());
    rule.setWrapText(true);
    getContent().add(rule);
    if (!character.isCreated() && !character.isGmMode()) {
      getContent().add(Banner.info(kind.getProcessName() + " ist erst im Karrieremodus möglich (GRW S. 112)."));
    }
    String above = initiation.getAboveAttributeHint();
    if (above != null) {
      getContent().add(Banner.warning(above));
    }
  }

  /** Steigert den Grad: Prüfung im Modell, dann Karmabuchung mit Bestätigung (S. 232, 284). */
  private void raise() {
    Initiation initiation = character.getInitiation();
    String problem = initiation.getRaiseProblem();
    if (problem != null) {
      host.services().warn(kind.getProcessName() + " nicht möglich", problem);
      return;
    }
    String label = "%s %d".formatted(kind.getGradeName(), initiation.getGrade() + 1);
    if (host.services().karmaChargeFailed(character, LogCategory.MAGIC_RESONANCE, label,
        initiation.getNextGradeKarmaCost())) {
      return;
    }
    initiation.raiseGrade();
    host.onInitiationChanged();
  }
}
