package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.armor.Armor;
import de.shalorian.chummer.model.character.armor.ArmorData;
import de.shalorian.chummer.model.character.armor.SpecialProtection;
import de.shalorian.chummer.utils.Numbers;
import java.util.List;
import org.jspecify.annotations.NonNull;

/**
 * Anzeigewerte eines Rüstungsteils für die Seite Rüstung und den PDF-Bogen, ohne JavaFX und damit testbar.
 *
 * @param category   Kategorie wie im GRW (S. 373)
 * @param ballistic  Ballistik samt Zubehör, bei Helmen und Schilden als Bonus („+1“, GRW S. 372)
 * @param impact     Stoß samt Zubehör, ebenso
 * @param protection beides zusammen, z.B. „8/6“ oder „+1/+2“
 * @param special    Sonderschutz durch Modifikationen ({@link Armor#getSpecialProtections()}, GRW S. 372)
 */
public record ArmorDetails(@NonNull String name, @NonNull String category, @NonNull String ballistic,
                    @NonNull String impact, @NonNull String protection, @NonNull String availability,
                    @NonNull String price, @NonNull String source, @NonNull List<SpecialProtection> special) {

  public static @NonNull ArmorDetails of(@NonNull Armor armor) {
    ArmorData data = armor.getData();
    String ballistic = value(data, armor.getBallistic());
    String impact = value(data, armor.getImpact());
    return new ArmorDetails(
        armor.getName(),
        data.category().getDisplayName(),
        ballistic,
        impact,
        ballistic + "/" + impact,
        data.availabilityText(),
        Numbers.nuyen(armor.getNuyenCost()),
        data.source() + " S. " + data.page(),
        armor.getSpecialProtections());
  }

  /** Helme und Schilde geben einen Bonus und zeigen ihn mit Vorzeichen, alles andere den Wert selbst. */
  private static @NonNull String value(@NonNull ArmorData data, int value) {
    return data.category().isBonus() ? Numbers.signed(value) : Numbers.integer(value);
  }
}
