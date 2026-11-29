package de.shalorian.chummer.model.character.quality;

import de.shalorian.chummer.model.character.CatalogEntry;
import de.shalorian.chummer.model.character.rulebook.Sourced;
import java.util.List;
import java.util.Set;
import org.jspecify.annotations.NonNull;

/**
 * Katalogeintrag einer Gabe oder eines Handicaps aus {@code qualities.xml}.
 *
 * @param bp          GP-Kosten; bei Handicaps negativ
 * @param page        gedruckte GRW-Seite, {@code 0} ohne Angabe
 * @param source      Kürzel des Regelwerks aus {@code books.xml}, z.B. {@code "SR4"}
 * @param note        Kurzwirkung in eigenen Worten, sonst leer
 * @param selection   was beim Kauf gewählt werden muss
 * @param selectLabel Bezeichnung des Auswahlfelds (z.B. "Substanz"), leer ohne Auswahl
 * @param selectGroup bei Auswahl einer Fertigkeit die Fertigkeitsgruppe, aus der sie stammen muss, sonst leer
 * @param level       Stufe bei Qualities mit Stufen (z.B. Hohe Schmerztoleranz 2), sonst 1; Stärke der Wirkung
 * @param notoriety   Beitrag zum Schlechten Ruf (GRW S. 308: +1 je genanntem Handicap, −1 je genannter Gabe), sonst 0
 * @param modifiers   Wirkungen mit Ziel und Zahl (Zusatzbände, z.B. Runner-Kompendium), sonst leer
 */
public record QualityData(
    @NonNull String name,
    int bp,
    @NonNull QualityType type,
    @NonNull Set<QualityBonusType> bonuses,
    int page,
    @NonNull String source,
    @NonNull String note,
    @NonNull QualitySelection selection,
    @NonNull String selectLabel,
    @NonNull String selectGroup,
    @NonNull QualityRules rules,
    int level,
    int notoriety,
    @NonNull List<QualityModifier> modifiers
) implements CatalogEntry, Sourced {}
