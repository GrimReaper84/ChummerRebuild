package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.cyberware.Cyberware;
import de.shalorian.chummer.model.character.cyberware.CyberwareData;
import de.shalorian.chummer.model.character.cyberware.ImplantEffect;
import de.shalorian.chummer.model.character.cyberware.LimbPart;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.GearCategory;
import de.shalorian.chummer.model.character.gear.GearData;
import de.shalorian.chummer.model.character.gear.MatrixStats;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import org.jspecify.annotations.NonNull;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Übersetzt Implantate und Glieder in die Zeilen der Tabellen auf der Seite Cyber- &amp; Bioware (ADR-095): unter einem
 * Basissystem bzw. Glied sein Zubehör, unter der Kommlink-Headware das eingebaute Kommlink (GRW S. 386) und darunter
 * dessen Einbauten. Die Knöpfe sind Icons (ADR-071); Einbauen ist bei voller Kapazität mit Grund gesperrt (ADR-069).
 */
final class ImplantLines {

  private final @NonNull Character character;
  private final @NonNull ImplantActions actions;

  ImplantLines(@NonNull Character character, @NonNull ImplantActions actions) {
    this.character = character;
    this.actions = actions;
  }

  /** Zeilen für Cyber- bzw. Bioware ohne Glieder, mit Zubehör und Kommlink. */
  @NonNull List<ImplantLine> implants(@NonNull List<Cyberware> implants) {
    List<ImplantLine> lines = new ArrayList<>();
    for (Cyberware implant : implants) {
      lines.add(implantLine(implant));
      for (Cyberware accessory : implant.getInstalled()) {
        lines.add(accessoryLine(implant, accessory, () -> implant.uninstall(accessory)));
        addCommlinkLines(lines, accessory);
      }
      addCommlinkLines(lines, implant);
    }
    return lines;
  }

  /** Zeilen für Cybergliedmaßen mit ihren Einbauten (GRW S. 389–391). */
  @NonNull List<ImplantLine> limbs(@NonNull List<Cyberware> limbs) {
    List<ImplantLine> lines = new ArrayList<>();
    for (Cyberware limb : limbs) {
      lines.add(limbLine(limb));
      for (Cyberware part : limb.getInstalled()) {
        lines.add(accessoryLine(limb, part, () -> character.getImplants().uninstallFromLimb(limb, part)));
        addCommlinkLines(lines, part);
      }
    }
    return lines;
  }

  private @NonNull ImplantLine implantLine(@NonNull Cyberware implant) {
    CyberwareData data = implant.getData();
    List<Node> buttons = new ArrayList<>();
    if (data.hasCapacity()) {
      buttons.add(installButton(implant, "Zubehör in " + implant.getName() + " einbauen"));
    }
    addCommlinkButton(buttons, implant);
    buttons.add(icon(FontAwesomeSolid.TRASH, implant.getName() + " entfernen", () -> actions.remove(implant)));
    return new ImplantLine(0, implant.getDisplayName(), data.category() + " · " + implant.getGrade().getDisplayName(),
        tooltip(data.note(), data.pageReference(data.page())), rating(implant),
        Numbers.essence(implant.getEssenceCost().doubleValue()), Numbers.nuyen(implant.getOwnNuyenCost()),
        effectText(implant), "", false, buttons);
  }

  private @NonNull ImplantLine limbLine(@NonNull Cyberware limb) {
    CyberwareData data = limb.getData();
    LimbPart part = data.limb().part();
    String values = part != null && part.hasAttributes()
        ? CyberwareTabBuilder.limbValuesText(limb.getLimbAttributes()) : "keine eigenen Attribute";
    // geschützte Leerzeichen: bei schmalem Fenster bricht die Wirkung zwischen den Werten um, nicht in einem Wert
    String effect = values + " · " + capacityText(limb);
    if (limb.getLimbArmor() > 0) {
      effect += " · Panzerung\u00A0" + Numbers.integer(limb.getLimbArmor());
    }
    String unarmed = limb.getUnarmedDamageText();
    List<Node> buttons = List.of(
        limb.isAttached()
            ? icon(FontAwesomeSolid.UNLINK, limb.getName() + " abnehmen", () -> actions.toggleAttached(limb))
            : icon(FontAwesomeSolid.LINK, limb.getName() + " anschließen", () -> actions.toggleAttached(limb)),
        installButton(limb, "Verbesserung oder Zubehör in " + limb.getName() + " einbauen"),
        icon(FontAwesomeSolid.TRASH, limb.getName() + " entfernen", () -> actions.remove(limb)));
    return new ImplantLine(0, limb.getDisplayName() + (limb.isAttached() ? "" : " (abgenommen)"),
        limb.getGrade().getDisplayName(), tooltip(data.note(), data.pageReference(data.page())), Numbers.NO_VALUE,
        Numbers.essence(limb.getEssenceCost().doubleValue()), Numbers.nuyen(limb.getOwnNuyenCost()), effect,
        unarmed == null ? "" : "Waffenlos mit diesem Glied: " + unarmed + " (GRW S. 390)", !limb.isAttached(),
        buttons);
  }

  /** Zubehör eines Basissystems bzw. Einbau eines Glieds: Kapazität statt Essenz, Ausbau über {@code uninstall}. */
  private @NonNull ImplantLine accessoryLine(@NonNull Cyberware base, @NonNull Cyberware accessory,
      @NonNull Runnable uninstall) {
    CyberwareData data = accessory.getData();
    String suffix = accessory.isPairedCopy() ? " (zweites Bein, Preis im ersten)" : "";
    List<Node> buttons = new ArrayList<>();
    // Kommlink-Headware in einem Glied (S. 385) nimmt wie implantiert ein Kommlink-Modell auf
    addCommlinkButton(buttons, accessory);
    buttons.add(icon(FontAwesomeSolid.TRASH, accessory.getName() + " ausbauen", () -> actions.change(uninstall)));
    return new ImplantLine(1, accessory.getDisplayName() + suffix, "",
        tooltip(data.note(), data.pageReference(data.page())), rating(accessory),
        "Kap. " + Numbers.integer(base.capacityNeed(data, accessory.getRating())),
        Numbers.nuyen(accessory.getNuyenCost()), "", "", false, buttons);
  }

  /**
   * Eingebautes Kommlink von {@code headware} samt Betriebssystem, darunter je Einbau (Module, Pakete, Programme,
   * Sim-Modul) eine Zeile; Programme mit Schalter „läuft“ (Prozessorlimit, GRW S. 261).
   */
  private void addCommlinkLines(@NonNull List<ImplantLine> lines, @NonNull Cyberware headware) {
    Gear commlink = headware.getCommlink();
    if (commlink == null) {
      return;
    }
    Gear operatingSystem = commlink.getOperatingSystem();
    String os = operatingSystem == null ? "ohne Betriebssystem" : operatingSystem.getName();
    GearData data = commlink.getData();
    List<Node> buttons = List.of(
        icon(FontAwesomeSolid.PUZZLE_PIECE, "In " + commlink.getName() + " einbauen",
            () -> actions.installIntoCommlink(commlink)),
        icon(FontAwesomeSolid.TRASH, commlink.getName() + " ausbauen", () -> actions.change(headware::removeCommlink)));
    lines.add(new ImplantLine(1, commlink.getName() + " (" + os + ")", "", data.pageReference(data.page()),
        Numbers.NO_VALUE, "", Numbers.nuyen(commlink.getNuyenCost()), commlinkStatsText(commlink), "", false,
        buttons));
    MatrixStats stats = Objects.requireNonNull(commlink.getMatrixStats());
    for (Gear part : commlink.getInstalled()) {
      if (part.getData().category() != GearCategory.OPERATING_SYSTEMS) { // steht schon in der Kommlinkzeile
        lines.add(commlinkPartLine(commlink, part, stats));
      }
    }
  }

  /** Ein Einbau im Headware-Kommlink; Programme zeigen ihre wirksame Stufe (höchstens System, GRW S. 271). */
  private @NonNull ImplantLine commlinkPartLine(@NonNull Gear commlink, @NonNull Gear part,
      @NonNull MatrixStats stats) {
    List<Node> controls = new ArrayList<>();
    if (part.isProgram()) {
      CheckBox running = new CheckBox("läuft");
      running.setSelected(part.isRunning());
      running.selectedProperty().addListener((_, _, value) -> actions.change(() -> part.setRunning(value)));
      controls.add(running);
    }
    controls.add(icon(FontAwesomeSolid.TRASH, part.getName() + " ausbauen",
        () -> actions.change(() -> commlink.uninstall(part))));
    GearData data = part.getData();
    return new ImplantLine(2, part.getDisplayName(), "", data.pageReference(data.page()), Numbers.NO_VALUE, "",
        Numbers.nuyen(part.getNuyenCost()),
        part.isProgram() ? "läuft mit Stufe " + Numbers.integer(stats.programRating(part.getRating())) : "", "",
        false, controls);
  }

  private void addCommlinkButton(@NonNull List<Node> buttons, @NonNull Cyberware headware) {
    if (headware.getData().acceptedGear() != null && headware.getCommlink() == null) {
      buttons.add(icon(FontAwesomeSolid.MOBILE_ALT, "Kommlink in " + headware.getName() + " einsetzen",
          () -> actions.installCommlink(headware)));
    }
  }

  /** Einbauen in Basissystem oder Glied, gesperrt mit Grund, wenn die Kapazität voll ist. */
  private @NonNull AppButton installButton(@NonNull Cyberware base, @NonNull String hint) {
    AppButton button = icon(FontAwesomeSolid.PUZZLE_PIECE, hint, () -> actions.installAccessory(base));
    String full = base.getCapacityFullProblem();
    if (full != null) {
      button.block(full);
    }
    return button;
  }

  private static @NonNull AppButton icon(@NonNull FontAwesomeSolid icon, @NonNull String hint,
      @NonNull Runnable action) {
    return AppButton.icon(icon, hint, action).compact();
  }

  private static @NonNull String rating(@NonNull Cyberware implant) {
    return implant.getData().hasRating() ? Numbers.integer(implant.getRating()) : Numbers.NO_VALUE;
  }

  /** Hinweis aus dem Katalog und Seite, durch Zeilenumbruch getrennt; leer, wenn beides fehlt. */
  private static @NonNull String tooltip(@NonNull String note, @NonNull String page) {
    return String.join("\n", Stream.of(note, page).filter(text -> !text.isEmpty()).toList());
  }

  private static @NonNull String capacityText(@NonNull Cyberware base) {
    return "Kapazität\u00A0" + Numbers.integer(base.getUsedCapacity()) + "/" + Numbers.integer(base.getCapacity());
  }

  /** Matrixwerte des eingebauten Kommlinks, dieselben Texte wie im Ausrüstungs-Detail ({@link GearDetails}). */
  private static @NonNull String commlinkStatsText(@NonNull Gear commlink) {
    GearDetails d = GearDetails.of(commlink);
    return "Prozessor %s, Signal %s, Firewall %s, System %s".formatted(d.processor(), d.signal(), d.firewall(),
        d.system());
  }

  /**
   * Kurzanzeige der rechnenden Wirkungen, z.B. „STR +2, GES +2“ oder „Durchgänge +1“; bei Basissystemen die belegte
   * Kapazität, bei Implantaten ohne Wirkung leer.
   */
  private static @NonNull String effectText(@NonNull Cyberware implant) {
    List<String> parts = new ArrayList<>();
    if (implant.getData().hasCapacity()) {
      parts.add(capacityText(implant));
    }
    if (implant.getData().acceptedGear() != null && implant.getCommlink() == null) {
      parts.add("kein Kommlink eingebaut");
    }
    for (ImplantEffect effect : implant.getData().effects()) {
      parts.add(effectPart(implant, effect));
    }
    return String.join(", ", parts);
  }

  private static @NonNull String effectPart(@NonNull Cyberware implant, @NonNull ImplantEffect effect) {
    int value = effect.value(implant.getRating());
    return switch (effect.type()) {
      case ATTRIBUTE -> AttributeType.valueOf(effect.target()).getAbbreviation() + " " + Numbers.signed(value);
      case INITIATIVE_PASSES -> "Durchgänge " + Numbers.signed(value);
      case ARMOR_BALLISTIC -> "Ballistik " + Numbers.signed(value);
      case ARMOR_IMPACT -> "Stoß " + Numbers.signed(value);
      case SKILL_GROUP_DICE -> effect.target() + " " + Numbers.signed(value);
      case SOCIAL_SKILL_DICE -> "soziale Fertigkeiten " + Numbers.signed(value);
      case PHYSICAL_SKILL_DICE -> "körperliche Fertigkeiten " + Numbers.signed(value);
      case KNOWLEDGE_SKILL_DICE -> "Wissensfertigkeiten " + Numbers.signed(value);
      case SELECTED_SKILL_DICE -> implant.getChoice() + " " + Numbers.signed(value);
      case WOUND_BOXES_IGNORED -> Numbers.integer(value) + " Kästchen ignoriert";
      case DNI -> "Neuralinterface";
      case SIM_MODULE -> value > 1 ? "heißes Sim" : "kaltes Sim";
      case SKILLWIRES -> "Aktionssofts bis Stufe " + Numbers.integer(value);
    };
  }
}
