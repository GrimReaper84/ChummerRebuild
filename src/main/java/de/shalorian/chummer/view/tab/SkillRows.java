package de.shalorian.chummer.view.tab;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.skill.Skill;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.component.AppButton;
import de.shalorian.chummer.view.component.AppText;
import de.shalorian.chummer.view.component.LockedValue;
import de.shalorian.chummer.view.component.Stepper;
import de.shalorian.chummer.view.grid.RowModel;
import java.util.List;
import java.util.stream.Collectors;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/** Baut die Zeilen der aktiven Fertigkeiten und verdrahtet sie über {@link IncrementWiring} (ADR-084). */
final class SkillRows {

  /** Einrückung von Gruppenmitgliedern und Exotik-Instanzen unter ihrer Grundzeile. */
  private static final int INDENT = 12;

  private final @NonNull Character character;
  private final @NonNull IncrementWiring wiring;
  private final @NonNull List<Runnable> refreshers;
  private final @NonNull SkillActions actions;

  SkillRows(@NonNull Character character, @NonNull IncrementWiring wiring, @NonNull List<Runnable> refreshers,
      @NonNull SkillActions actions) {
    this.character = character;
    this.wiring = wiring;
    this.refreshers = refreshers;
    this.actions = actions;
  }

  /**
   * Zeile einer Fertigkeit; als Mitglied einer noch gekoppelten Gruppe mit gesperrtem Gruppenwert und Grund (ADR-069).
   *
   * @param parentGroup Gruppe, unter deren Zeile sie eingerückt steht; {@code null} für eine eigenständige Zeile
   */
  @NonNull SkillRow skill(@NonNull Skill skill, @Nullable String parentGroup) {
    boolean template = skill.isExoticTemplate();
    boolean instance = skill.getExoticTarget() != null;
    String group = skill.getGroupName();
    AppText cost = cost();
    Node value;
    if (template) {
      value = new Region();
    } else if (group != null && character.isGroupCoupled(group)) {
      value = lockedValue(skill, group);
      cost.setText("Gruppe");
    } else {
      value = wiring.stepper(refreshers, skillModel(skill), character, LogCategory.SKILL, cost);
    }
    Node action = template ? new Region() : instance ? removeButton(skill) : specializationButton(skill);
    return new SkillRow(name(skill, parentGroup != null || instance), value, pool(skill), action, cost,
        searchText(skill), parentGroup, () -> skill.getRating() > 0);
  }

  /**
   * Kopfzeile einer Fertigkeitsgruppe mit gemeinsamem Wert; ausgekoppelt nur noch der Name.
   *
   * @param collapse Knopf zum Zuklappen der Mitglieder, {@code null} ohne Mitglieder darunter
   */
  @NonNull SkillRow group(@NonNull String groupName, @NonNull List<Skill> members, @Nullable AppButton collapse) {
    boolean coupled = character.isGroupCoupled(groupName);
    AppText cost = cost();
    Node value = coupled
        ? wiring.stepper(refreshers, groupModel(groupName), character, LogCategory.SKILL, cost) : new Region();
    AppText title = AppText.title(groupName);
    title.setMinWidth(Region.USE_PREF_SIZE);
    VBox text = new VBox(title, AppText.small(coupled ? "Gruppe" : "Gruppe, ausgekoppelt"));
    HBox name = collapse == null ? new HBox(text) : new HBox(4, collapse, text);
    name.setAlignment(Pos.CENTER_LEFT);
    // Die Suche nach einem Mitglied zeigt auch seine Gruppe, weil dort gesteigert wird.
    String searchText = members.stream().map(SkillRows::searchText).collect(Collectors.joining(" ", groupName + " ", ""));
    return new SkillRow(name, value, new Region(), coupled ? decoupleButton(groupName) : new Region(), cost,
        searchText, null, () -> members.stream().anyMatch(skill -> skill.getRating() > 0));
  }

  private static @NonNull String searchText(@NonNull Skill skill) {
    String group = skill.getGroupName();
    return String.join(" ", skill.getName(), origin(skill), group == null ? "" : group);
  }

  private static @NonNull String origin(@NonNull Skill skill) {
    return AttributeType.abbreviationOf(skill.getLinkedAttribute()) + " · " + skill.getCategory().getDisplayName();
  }

  private static @NonNull Node name(@NonNull Skill skill, boolean indented) {
    VBox name = new VBox(AppText.body(skill.getName()), AppText.small(origin(skill)));
    name.setPadding(new Insets(0, 0, 0, indented ? INDENT : 0));
    return name;
  }

  private static @NonNull AppText cost() {
    AppText cost = AppText.numberSmall("");
    cost.setMinWidth(Region.USE_PREF_SIZE);
    return cost;
  }

  private @NonNull Node pool(@NonNull Skill skill) {
    Label pool = DicePoolLabel.create();
    Runnable refresh = () -> DicePoolLabel.show(pool, character.getSkillDicePool(skill),
        character.getEffectiveSkillRating(skill), skill.getSpecialization());
    refreshers.add(refresh);
    refresh.run();
    return pool;
  }

  private @NonNull Node lockedValue(@NonNull Skill skill, @NonNull String group) {
    LockedValue value = new LockedValue((character.canDecoupleGroups() ? "Teil der Gruppe %s: erst auskoppeln"
        : "Teil der Gruppe %s: bei der Erschaffung nicht auflösbar (GRW S. 108)").formatted(group));
    Runnable refresh = () -> value.show(Numbers.integer(skill.getRating()));
    refreshers.add(refresh);
    refresh.run();
    return value;
  }

  private @NonNull Node specializationButton(@NonNull Skill skill) {
    SpecializationButton button = new SpecializationButton(() -> actions.editSpecialization(skill));
    Runnable refresh = () -> button.show(skill.getSpecialization(), character.getSkillSpecializationProblem(skill));
    refreshers.add(refresh);
    refresh.run();
    return button;
  }

  /** Entfernt eine Exotik-Instanz, nur bei der Erschaffung bzw. im Spielleiter-Modus; sonst gesperrt mit Grund. */
  private @NonNull Node removeButton(@NonNull Skill skill) {
    AppButton button = AppButton.icon(FontAwesomeSolid.TRASH, "Entfernen", () -> actions.removeExotic(skill)).compact();
    Runnable refresh = () -> {
      String problem = character.getExoticSkillRemovalProblem(skill);
      if (problem == null) {
        button.unblock();
      } else {
        button.block(problem);
      }
    };
    refreshers.add(refresh);
    refresh.run();
    return button;
  }

  /**
   * Nur wo Auskoppeln erlaubt ist ({@link Character#canDecoupleGroups()}, GRW S. 108). Icon und Text, weil es selten und
   * folgenreich ist (ADR-071). UNLINK ist der ältere Name desselben Zeichens, das FontAwesome 6 „link-slash“ nennt.
   */
  private @NonNull Node decoupleButton(@NonNull String groupName) {
    if (!character.canDecoupleGroups()) {
      return new Region();
    }
    AppButton button = AppButton.secondary("Auskoppeln", () -> actions.decouple(groupName))
        .withIcon(FontAwesomeSolid.UNLINK).withHint("Fertigkeitsgruppe " + groupName + " auskoppeln").compact();
    button.setMinWidth(Region.USE_PREF_SIZE);
    return button;
  }

  private @NonNull RowModel groupModel(@NonNull String groupName) {
    return new RowModel() {
      @Override
      public int value() {
        return character.getGroupRating(groupName);
      }

      @Override
      public int min() {
        return 0;
      }

      @Override
      public int max() {
        return Skill.MAX_RATING;
      }

      @Override
      public @Nullable String incrementProblem() {
        return character.getGroupRaiseProblem(groupName);
      }

      @Override
      public int bpStepCost() {
        return 10;
      }

      @Override
      public @NonNull String bpDisplayText() {
        int rating = character.getGroupRating(groupName);
        return rating == 0 ? "–" : (rating * 10) + " BP";
      }

      @Override
      public int karmaStepCost() {
        return character.getGroupKarmaCost(groupName);
      }

      @Override
      public void increment() {
        character.raiseGroup(groupName);
      }

      @Override
      public void decrement() {
        character.lowerGroup(groupName);
      }

      @Override
      public @NonNull String actionLabel(int from, int to) {
        return groupName + " " + from + " → " + to;
      }
    };
  }

  private @NonNull RowModel skillModel(@NonNull Skill skill) {
    return new RowModel() {
      @Override
      public int value() {
        return skill.getRating();
      }

      @Override
      public int min() {
        return 0;
      }

      @Override
      public int max() {
        return skill.getMaxRating();
      }

      @Override
      public @Nullable String incrementProblem() {
        return character.getSkillRaiseProblem(skill);
      }

      @Override
      public int bpStepCost() {
        return skill.getBpCostPerRating(character.isSkillCostDoubled(skill.getCategory()));
      }

      @Override
      public @NonNull String bpDisplayText() {
        boolean doubled = character.isSkillCostDoubled(skill.getCategory());
        return skill.getRating() == 0 ? "–" : skill.getBpCost(doubled) + " BP";
      }

      @Override
      public int karmaStepCost() {
        return character.getSkillKarmaCost(skill);
      }

      @Override
      public void increment() {
        skill.setRating(skill.getRating() + 1);
      }

      @Override
      public void decrement() {
        skill.setRating(skill.getRating() - 1);
      }

      @Override
      public @NonNull String actionLabel(int from, int to) {
        return skill.getName() + " " + from + " → " + to;
      }
    };
  }
}
