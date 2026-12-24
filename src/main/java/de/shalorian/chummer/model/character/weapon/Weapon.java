package de.shalorian.chummer.model.character.weapon;

import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.GearCategory;
import de.shalorian.chummer.model.character.option.RuleOptions;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Eine gekaufte Waffe eines Charakters: referenziert einen {@link WeaponData}-Katalogeintrag, — nur
 * beim Bogen — die gewählte Stufe (Mindeststärke) und das montierte Zubehör. Dieselbe Waffe darf
 * mehrfach gekauft werden, daher arbeitet {@code Equipment#removeWeapon} über die Objektreferenz.
 *
 * <p>Montageregeln (SR4-Grundregelwerk S. 357, 367/368): Zubehör braucht eine passende, freie
 * Halterung der Waffenkategorie (je Halterung ein Teil), Zubehör ohne Halterung ist mehrfach möglich. Eingebautes Zubehör belegt keine Halterung.
 * Dazu kommen die Sonderregeln aus {@link AccessoryRule} und die Beschränkung der Projektilwaffen.
 *
 * <p><b>Pfeile:</b> Ein Bogen führt seine Pfeile als Stapel ({@link Gear} der Kategorie {@link
 * GearCategory#ARROWS}, Nutzerentscheidung 2026-10-04: Pfeile im Waffen-Tab am Bogen). Gleiche Pfeile
 * werden zusammengeführt; ihr Preis zählt zur Waffe. GRW S. 361: Der Schaden richtet sich nach der
 * niedrigeren Stufe von Pfeil und Bogen ({@link #getArrowDamageText(Gear)}).
 */
public class Weapon {

  /** Herkunft des waffenlosen Grundangriffs (GRW S. 188), den jeder Charakter hat. */
  public static final String ALWAYS_AVAILABLE = "immer vorhanden";

  /** Gratis-Anteil (Nuyen) aus dem Spielleiter-Modus bei der Erschaffung, ADR-070; zählt nicht ins Restgeld. */
  private int gmFreeNuyen;
  private final @NonNull WeaponData data;
  private final int rating;
  private final List<WeaponAccessory> accessories = new ArrayList<>();
  /** Namen der mitgelieferten Teile, die ersetzt oder ausgebaut sind (siehe {@link #getIncluded()}). */
  private final List<String> retiredIncluded = new ArrayList<>();
  private final List<Gear> arrows = new ArrayList<>();
  private final @NonNull String builtInSource;
  private final @Nullable Integer fixedStrength;
  /** Geladene Munition (Stapel der Ausrüstung), {@code null} für Standardmunition; geprüft wird in {@code Equipment}. */
  private @Nullable Gear loadedAmmo;

  /**
   * Waffe mit Stufe.
   *
   * @param rating bei Waffen mit Stufe in [{@value WeaponData#MIN_RATING}, {@link
   *               WeaponData#maxRating()}], sonst {@code 0}
   * @throws IllegalArgumentException bei unzulässiger Stufe
   */
  public Weapon(@NonNull WeaponData data, int rating) {
    if (!data.isValidRating(rating)) {
      throw new IllegalArgumentException(
          "%s: Stufe %d ist nicht zulässig (max. %d)".formatted(data.name(), rating,
              data.maxRating()));
    }
    this.data = data;
    this.rating = rating;
    this.builtInSource = "";
    this.fixedStrength = null;
  }

  /** Waffe ohne Stufe. */
  public Weapon(@NonNull WeaponData data) {
    this(data, 0);
  }

  /**
   * Eingebaute Waffe ohne Stufe ({@link WeaponData#builtIn()}), z.B. aus Rüstung oder einem Cyberglied.
   *
   * @param builtInSource woher sie kommt, für die Anzeige („aus Rüstung“, „Implantat, linker Arm“)
   * @param fixedStrength Stärke, nach der sie rechnet (STR des Cyberglieds, S. 389/390), oder {@code null} für die des
   *                      Charakters
   */
  public Weapon(@NonNull WeaponData data, @NonNull String builtInSource, @Nullable Integer fixedStrength) {
    this.data = data;
    this.rating = 0;
    this.builtInSource = builtInSource;
    this.fixedStrength = fixedStrength;
  }

  /** Herkunft einer eingebauten Waffe, sonst leer. */
  public @NonNull String getBuiltInSource() {
    return builtInSource;
  }

  public @NonNull WeaponData getData() {
    return data;
  }

  public @NonNull String getName() {
    return data.name();
  }

  /** Gewählte Stufe, bzw. {@code 0} bei Waffen ohne Stufe. */
  public int getRating() {
    return rating;
  }

  /** Anzeigename inkl. Stufe, z.B. "Bogen (Stufe 4)". */
  public @NonNull String getDisplayName() {
    return data.hasRating() ? data.name() + " (Stufe " + rating + ")" : data.name();
  }

  /** Preis der Waffe selbst (ohne Zubehör). */
  public int getNuyenCost() {
    return data.costFor(rating);
  }

  /**
   * Preis der Waffe einschließlich des gekauften Zubehörs und der Pfeile; eingebautes Zubehör ist im
   * Preis enthalten.
   */
  public int getTotalNuyenCost() {
    return getNuyenCost() + accessories.stream().mapToInt(a -> getAccessoryNuyenCost(a.data())).sum()
        + arrows.stream().mapToInt(Gear::getNuyenCost).sum();
  }

  /**
   * Preis eines Zubehörteils an dieser Waffe; das interne Smartgunsystem kostet den Waffenpreis (GRW
   * S. 368).
   */
  public int getAccessoryNuyenCost(@NonNull AccessoryData accessory) {
    return accessory.costFor(getNuyenCost());
  }

  /**
   * Rückstoßkompensation einschließlich des gekauften Zubehörs: Tabellenwert plus RK des Zubehörs,
   * fest eingebautes Zubehör (Gasventilsystem) in beiden Werten, alles andere nur im Klammerwert
   * (siehe {@link Recoil}). Eingebautes Zubehör ist im Tabellenwert schon enthalten; ersetzte bzw. ausgebaute
   * mitgelieferte Teile ziehen ihre RK wieder ab.
   */
  public @NonNull Recoil getRecoil() {
    int fixedRc = 0;
    int removableRc = 0;
    for (IncludedAccessory included : data.included()) {
      if (retiredIncluded.contains(included.name())) {
        if (included.isPermanent()) {
          fixedRc -= included.rc();
        } else {
          removableRc -= included.rc();
        }
      }
    }
    for (WeaponAccessory accessory : accessories) {
      if (accessory.data().isPermanent()) {
        fixedRc += accessory.data().rc();
      } else {
        removableRc += accessory.data().rc();
      }
    }
    return data.recoil().plus(fixedRc, removableRc);
  }

  // --- Zubehör ---

  /** Gekauftes Zubehör in Kaufreihenfolge (ohne eingebautes, siehe {@link WeaponData#included()}). */
  public @NonNull List<WeaponAccessory> getAccessories() {
    return Collections.unmodifiableList(accessories);
  }

  /** Mitgeliefertes Zubehör, das noch an der Waffe ist (ohne ersetzte und ausgebaute Teile). */
  public @NonNull List<IncludedAccessory> getIncluded() {
    return data.included().stream().filter(i -> !retiredIncluded.contains(i.name())).toList();
  }

  /** Namen der ersetzten bzw. ausgebauten mitgelieferten Teile, für die Speicherdatei. */
  public @NonNull List<String> getRetiredIncluded() {
    return Collections.unmodifiableList(retiredIncluded);
  }

  /**
   * Mitgeliefertes Teil, das {@code accessory} beim Einbau ersetzt, oder {@code null}. Ersetzt wird ein mitgeliefertes
   * Teil mit derselben Einmal-Regel (Gasventil, Smartgun, Schockpolster), solange nichts im GRW widerspricht
   * (Nutzerentscheidung 2026-11-24): Ein Gasventil lässt sich laut S. 367 weder ausbauen noch durch ein zweites
   * ergänzen, ein stärkeres darf das vorhandene aber aufrüsten; es bleibt fest eingebaut. Das interne Gasventil der
   * White Knight ist laut Waffentext nicht aufwertbar.
   */
  public @Nullable IncludedAccessory replacementFor(@NonNull AccessoryData accessory) {
    AccessoryRule rule = accessory.rule();
    if (rule == null || !rule.isOnePerWeapon()
        || accessories.stream().anyMatch(a -> a.data().rule() == rule)) {
      return null;
    }
    return getIncluded().stream()
        .filter(i -> i.rule() == rule && i.replaceable())
        .filter(i -> rule != AccessoryRule.GAS_VENT || accessory.rc() > i.rc())
        .findFirst()
        .orElse(null);
  }

  /** Mitgeliefertes Teil mit demselben Namen wie {@code accessory} (z.B. ein zweiter Schallunterdrücker), oder null. */
  public @Nullable IncludedAccessory includedDuplicate(@NonNull AccessoryData accessory) {
    return getIncluded().stream().filter(i -> i.name().equals(accessory.name())).findFirst().orElse(null);
  }

  /**
   * Warum die Waffe nicht entfernt oder verkauft werden kann, oder {@code null} bei einer gekauften Waffe. Eingebaute
   * Waffen kommen und gehen mit ihrer Herkunft (Schilde und Schockstreifen der Rüstung, GRW S. 373; Implantate; Gaben),
   * den waffenlosen Angriff hat jeder Charakter (GRW S. 188).
   */
  public @Nullable String getRemovalProblem() {
    if (!data.builtIn()) {
      return null;
    }
    return ALWAYS_AVAILABLE.equals(builtInSource) ? "Immer vorhanden (GRW S. 188)"
        : "Kommt mit: " + builtInSource;
  }

  /**
   * Warum in diese Waffe kein Zubehör eingebaut werden kann, oder {@code null}: Eingebaute Waffen werden nicht
   * aufgerüstet, Nahkampf- und Wurfwaffen haben kein Zubehör (nur Feuer- und Projektilwaffen nehmen welches auf).
   * Ob ein bestimmtes Teil passt, prüft {@link #mountProblem}.
   */
  public @Nullable String getAccessoryProblem() {
    if (data.builtIn()) {
      return "Eingebaute Waffen nehmen kein Zubehör auf";
    }
    return data.category().acceptsAccessories() ? null : "Nahkampf- und Wurfwaffen haben kein Zubehör";
  }

  /**
   * Ob die Waffe Munition aus der Ausrüstung laden kann: Feuerwaffen mit gekaufter Munition (GRW S. 369), aber keine
   * eingebauten Waffen.
   */
  public boolean loadsAmmunition() {
    return data.category().usesAmmunition() && !data.builtIn();
  }

  /**
   * Warum {@code accessory} nicht ausgebaut werden kann, oder {@code null}: Fest eingebaute Teile wie das
   * Gasventilsystem bleiben in der Waffe (GRW S. 367).
   */
  public static @Nullable String accessoryRemovalProblem(@NonNull WeaponAccessory accessory) {
    return accessory.data().isPermanent() ? "Fest eingebaut (GRW S. 367)" : null;
  }

  /**
   * Warum mitgelieferte Teile nicht ausgebaut werden können, oder {@code null}: Das geht nur mit der Regel-Option
   * {@link RuleOptions#isRemoveIncludedParts()}, für Gasventile eine Hausregel gegen GRW S. 367 (ADR-071).
   */
  public static @Nullable String includedRemovalProblem(@NonNull RuleOptions options) {
    return options.isRemoveIncludedParts() ? null
        : "Mitgeliefert, nicht ausbaubar (Regel-Option „Mitgelieferte Teile von Waffen ausbauen“).";
  }

  /**
   * Legt ein mitgeliefertes Teil still: ausgebaut ({@link #includedRemovalProblem} prüft der Aufrufer) bzw. beim Laden
   * einer Speicherdatei. Ohne Erstattung, die RK sinkt entsprechend.
   */
  public void removeIncluded(@NonNull String name) {
    if (!retiredIncluded.contains(name)) {
      retiredIncluded.add(name);
    }
  }

  /**
   * Warum {@code accessory} nicht an diese Waffe passt, oder {@code null}, wenn es sich montieren
   * lässt (dann gibt es auch mindestens eine freie Halterung, siehe {@link #freeMounts}).
   */
  public @Nullable String mountProblem(@NonNull AccessoryData accessory) {
    WeaponCategory category = data.category();
    if (!category.acceptsAccessories()) {
      return "Nahkampf- und Wurfwaffen haben kein Zubehör.";
    }
    if (category.isProjectile() && !accessory.projectile()) {
      return "An Projektilwaffen passen nur Lasermarkierer oder Smartgunsystem (GRW S. 357).";
    }
    AccessoryRule rule = accessory.rule();
    if (rule != null && !rule.allows(data)) {
      return accessory.name() + ": " + rule.getRestriction() + " (GRW S. 367/368)";
    }
    if (rule != null && rule.isOnePerWeapon()) {
      if (replacementFor(accessory) != null) {
        return null;
      }
      String holder = ruleHolder(rule);
      if (holder != null) {
        return "Die Waffe hat bereits " + holder + "." + (upgradeableGasVent(rule)
            ? " Nur ein stärkeres Gasventil kann es ersetzen." : "");
      }
    }
    if (accessory.needsMount() && freeMounts(accessory).isEmpty()) {
      boolean fits = accessory.mounts().stream().anyMatch(category.mounts()::contains);
      return fits
          ? "Passende Halterung (" + accessory.mountsText() + ") ist bereits belegt"
          : category.getDisplayName() + " haben keine Halterung " + accessory.mountsText()
              + " (GRW S. 357)";
    }
    return null;
  }

  /** Ob ein mitgeliefertes, aufwertbares Gasventil die Regel hält (für den Hinweis auf ein stärkeres). */
  private boolean upgradeableGasVent(@NonNull AccessoryRule rule) {
    return rule == AccessoryRule.GAS_VENT && accessories.stream().noneMatch(a -> a.data().rule() == rule)
        && getIncluded().stream().anyMatch(i -> i.rule() == rule && i.replaceable());
  }

  /** Freie Halterungen der Waffe, an die {@code accessory} passt (leer bei Zubehör ohne Halterung). */
  public @NonNull List<Mount> freeMounts(@NonNull AccessoryData accessory) {
    Set<Mount> available = data.category().mounts();
    return accessory.mounts().stream()
        .filter(available::contains)
        .filter(mount -> accessories.stream().noneMatch(a -> a.mount() == mount))
        .toList();
  }

  /**
   * Montiert ein Zubehörteil. Die Verfügbarkeit bei der Erschaffung prüft die UI (wie bei Waffen). Ersetzt es ein
   * mitgeliefertes Teil ({@link #replacementFor}), sitzt es an dessen Stelle: ohne Halterung (eine angegebene wird
   * ignoriert), und das mitgelieferte Teil entfällt.
   *
   * @throws IllegalArgumentException wenn das Teil laut {@link #mountProblem} nicht passt oder die
   *                                  Halterung nicht frei bzw. nicht angegeben ist
   */
  public void addAccessory(@NonNull WeaponAccessory accessory) {
    AccessoryData accessoryData = accessory.data();
    String problem = mountProblem(accessoryData);
    if (problem != null) {
      throw new IllegalArgumentException(problem);
    }
    IncludedAccessory replaced = replacementFor(accessoryData);
    if (replaced != null) {
      removeIncluded(replaced.name());
      accessories.add(new WeaponAccessory(accessoryData, null, replaced.name()));
      return;
    }
    Mount mount = accessory.mount();
    boolean mountValid = accessoryData.needsMount()
        ? mount != null && freeMounts(accessoryData).contains(mount)
        : mount == null;
    if (!mountValid) {
      throw new IllegalArgumentException("%s: Halterung %s ist nicht zulässig".formatted(
          accessoryData.name(), mount == null ? "fehlt" : mount.getDisplayName()));
    }
    accessories.add(accessory);
  }

  /**
   * Entfernt ein Zubehörteil.
   *
   * @throws IllegalStateException bei fest eingebautem Zubehör (GRW S. 367: Gasventile bleiben nach
   *                               dem Einbau drin)
   */
  public void removeAccessory(@NonNull WeaponAccessory accessory) {
    if (accessory.data().isPermanent()) {
      throw new IllegalStateException(accessory.getName() + " kann nicht entfernt werden");
    }
    accessories.remove(accessory);
    // Ein Ersatzteil saß an der Stelle des mitgelieferten; ausgebaut ist dann wieder das mitgelieferte Teil da, sonst
    // ginge es ohne die Regel-Option verloren (ADR-071).
    String replaced = accessory.replaces();
    if (replaced != null) {
      retiredIncluded.remove(replaced);
    }
  }

  /**
   * Gewählter Munitionsstapel, oder {@code null}. Ob er noch zur Ausrüstung gehört, prüft {@code
   * Equipment#getLoadedAmmo}.
   */
  public @Nullable Gear getLoadedAmmoStack() {
    return loadedAmmo;
  }

  /** Setzt den Munitionsstapel ohne Prüfung; Prüfung und Regeln in {@code Equipment#loadAmmo}. */
  public void setLoadedAmmoStack(@Nullable Gear ammo) {
    this.loadedAmmo = ammo;
  }

  /** Ob die Waffe ein Smartgunsystem hat, mitgeliefert oder eingebaut (GRW S. 368). */
  public boolean hasSmartgun() {
    return ruleHolder(AccessoryRule.SMARTGUN) != null;
  }

  /** Ob die Waffe einen Lasermarkierer trägt (GRW S. 368). */
  public boolean hasLaserSight() {
    return ruleHolder(AccessoryRule.LASER_SIGHT) != null;
  }

  /**
   * Name des Teils mit dieser Regel (mitgeliefertes zuerst) für den Hinweistext, oder {@code null},
   * wenn die Waffe keines hat.
   */
  private @Nullable String ruleHolder(@NonNull AccessoryRule rule) {
    return getIncluded().stream().filter(i -> i.rule() == rule)
        .map(i -> i.name() + " (mitgeliefert)")
        .findFirst()
        .orElseGet(() -> accessories.stream().filter(a -> a.data().rule() == rule)
            .map(WeaponAccessory::getName).findFirst().orElse(null));
  }

  // --- Pfeile ---

  /** Ob die Waffe Pfeile führt (nur Bögen). */
  public boolean takesArrows() {
    return data.category() == WeaponCategory.BOWS;
  }

  /** Pfeilstapel in Kaufreihenfolge. */
  public @NonNull List<Gear> getArrows() {
    return Collections.unmodifiableList(arrows);
  }

  /**
   * Fügt Pfeile hinzu; gleiche Pfeile (Sorte und Stufe) werden mit einem vorhandenen Stapel
   * zusammengeführt.
   *
   * @return der Stapel, der die Pfeile jetzt enthält
   * @throws IllegalArgumentException wenn die Waffe kein Bogen ist oder {@code item} kein Pfeil
   */
  public @NonNull Gear addArrows(@NonNull Gear item) {
    if (!takesArrows() || item.getData().category() != GearCategory.ARROWS) {
      throw new IllegalArgumentException(item.getName() + " passt nicht zu " + data.name());
    }
    for (Gear stack : arrows) {
      if (stack.isSameKind(item)) {
        stack.setQuantity(stack.getQuantity() + item.getQuantity());
        return stack;
      }
    }
    arrows.add(item);
    return item;
  }

  /** Entfernt genau diesen Pfeilstapel. */
  public void removeArrows(@NonNull Gear stack) {
    arrows.remove(stack);
  }

  /**
   * Schaden mit diesen Pfeilen: Bogenschaden nach der niedrigeren Stufe von Pfeil und Bogen (GRW
   * S. 361), z.B. Bogen Stufe 6 mit Pfeilen Stufe 4 → "(4 + 2)K" = "6K".
   */
  public @NonNull String getArrowDamageText(@NonNull Gear stack) {
    return WeaponDamage.evaluate(data.damage(), Math.min(stack.getRating(), rating));
  }

  /** Verfügbarkeit dieser Waffe in ihrer Stufe, wie im GRW angezeigt (z.B. "8" beim Bogen Stufe 4). */
  public @NonNull String getAvailabilityText() {
    return data.availability().displayText(rating);
  }

  /**
   * Schaden für einen Träger mit der angegebenen Stärke (siehe {@link WeaponDamage}), z.B. "6K" beim
   * Katana mit STR 5. Codes ohne Stärkebezug werden unverändert geliefert.
   */
  public @NonNull String getDamageText(int strength) {
    return WeaponDamage.evaluate(data.damage(), effectiveStrength(strength));
  }

  /**
   * Reichweitenstufen für einen Schützen bzw. Werfer mit der angegebenen Stärke, oder {@code null}
   * bei Nahkampfwaffen.
   */
  public @Nullable RangeBands getRangeBands(int strength) {
    WeaponRange range = data.range();
    return range == null ? null : range.bands(effectiveStrength(strength));
  }

  /**
   * Stärke, nach der Schaden und Reichweite berechnet werden: beim Bogen seine Mindeststärke (= Stufe), bei einer
   * Waffe in einem Cyberglied dessen Stärke (S. 389/390), sonst die des Charakters. GRW S. 361: Beim Bogen bestimmt
   * die Mindeststärke Schaden und Reichweite. Der Schaden mit bestimmten Pfeilen steht in
   * {@link #getArrowDamageText(Gear)}.
   */
  private int effectiveStrength(int strength) {
    if (data.hasRating()) {
      return rating;
    }
    return fixedStrength == null ? strength : fixedStrength;
  }

  /** Gratis-Anteil (Nuyen) aus dem Spielleiter-Modus bei der Erschaffung (ADR-070). */
  public int getGmFreeNuyen() {
    return gmFreeNuyen;
  }

  public void setGmFreeNuyen(int gmFreeNuyen) {
    this.gmFreeNuyen = Math.max(0, gmFreeNuyen);
  }
}
