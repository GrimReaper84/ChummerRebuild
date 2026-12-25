package de.shalorian.chummer.view;

import static de.shalorian.chummer.view.grid.GridSupport.setWarnStyle;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.LogEntry;
import de.shalorian.chummer.model.character.condition.CheatSheetItem;
import de.shalorian.chummer.model.character.creation.StartKarma;
import de.shalorian.chummer.model.character.initiation.TechniqueKind;
import de.shalorian.chummer.model.character.metatype.MetatypeData;
import de.shalorian.chummer.model.character.option.RuleOptions;
import de.shalorian.chummer.model.character.quality.CharacterQuality;
import de.shalorian.chummer.utils.Numbers;
import de.shalorian.chummer.view.converter.MetatypeListCell;
import de.shalorian.chummer.view.dialog.DialogButtons;
import de.shalorian.chummer.view.dialog.DialogHandle;
import de.shalorian.chummer.view.dialog.FinalizeDialogController;
import de.shalorian.chummer.view.shell.CharacterSection;
import de.shalorian.chummer.view.shell.FloatingButtonPosition;
import de.shalorian.chummer.view.shell.FooterText;
import de.shalorian.chummer.view.shell.SectionNavigator;
import de.shalorian.chummer.view.shell.SlidePanel;
import de.shalorian.chummer.view.tab.AdeptTabBuilder;
import de.shalorian.chummer.view.tab.AttributeTabBuilder;
import de.shalorian.chummer.view.tab.BiographyTabBuilder;
import de.shalorian.chummer.view.tab.CheatSheetTabBuilder;
import de.shalorian.chummer.view.tab.CharacterTabHost;
import de.shalorian.chummer.view.tab.ContactTabBuilder;
import de.shalorian.chummer.view.tab.CyberwareTabBuilder;
import de.shalorian.chummer.view.tab.IncrementWiring;
import de.shalorian.chummer.view.tab.InitiationTabBuilder;
import de.shalorian.chummer.view.tab.LifestyleTabBuilder;
import de.shalorian.chummer.view.tab.LogTabBuilder;
import de.shalorian.chummer.view.tab.MagicTabBuilder;
import de.shalorian.chummer.view.tab.QualityTabBuilder;
import de.shalorian.chummer.view.tab.SkillTabBuilder;
import de.shalorian.chummer.view.tab.StatusOverviewBuilder;
import de.shalorian.chummer.view.tab.StreetGearTabBuilder;
import de.shalorian.chummer.view.tab.TabServices;
import de.shalorian.chummer.view.tab.TechnomancerTabBuilder;
import de.shalorian.chummer.view.tab.VehicleTabBuilder;
import java.io.IOException;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import javafx.css.PseudoClass;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.kordamp.ikonli.fontawesome6.FontAwesomeSolid;

/**
 * Charakterbogen: hält die FXML-Knoten, die Seitenleiste ({@link SectionNavigator}) mit den Seiten der Bereiche, den
 * Kopfbereich (BP, Nuyen, Abschluss, Modus) und die Nutzbarkeit der Bereiche Magie, Adeptenkräfte und Technomancer.
 * Den Inhalt der Bereiche bauen die Builder in {@code view.tab}; ihre fachlichen Rückmeldungen ({@link
 * CharacterTabHost}) laufen hier zusammen, und hier wird entschieden, was neu gebaut wird.
 */
public class CharacterViewController implements CharacterTabHost {

  private static final PseudoClass BLOCKED = PseudoClass.getPseudoClass("blocked");

  @FXML
  private Label nameLabel;
  @FXML
  private Label gmBanner;
  @FXML
  private ComboBox<MetatypeData> metatypeBox;
  @FXML
  private VBox attributeGridHost;
  @FXML
  private ScrollPane skillsScroll;
  @FXML
  private FlowPane skillToolbar;
  @FXML
  private VBox skillsContainer;
  @FXML
  private Button finalizeBtn;
  @FXML
  private Button undoBtn;
  @FXML
  private HBox nuyenBpBox;
  @FXML
  private HBox startKarmaBox;
  @FXML
  private Label startKarmaLabel;
  @FXML
  private Button startKarmaBtn;
  @FXML
  private Label nuyenBpValueLabel;
  @FXML
  private Button nuyenBpMinusBtn;
  @FXML
  private Button nuyenBpPlusBtn;
  @FXML
  private Label metatypeLabelCareer;
  @FXML
  private TableView<LogEntry> karmaTable;
  @FXML
  private TableView<LogEntry> nuyenTable;
  @FXML
  private Label karmaTotalLabel;
  @FXML
  private Label nuyenTotalLabel;
  @FXML
  private Label footerLabel;
  @FXML
  private VBox qualitiesContainer;
  @FXML
  private VBox cheatSheetContainer;
  @FXML
  private VBox contactsContainer;
  @FXML
  private VBox biographyContainer;
  @FXML
  private BorderPane rootPane;
  @FXML
  private StackPane contentHost;
  @FXML
  private VBox magicContainer;
  @FXML
  private VBox adeptContainer;
  @FXML
  private VBox technomancerContainer;
  @FXML
  private VBox initiationContainer;
  @FXML
  private Node initiationPage;
  // Seiten der Bereiche (FXML fx:define), angezeigt vom SectionNavigator
  @FXML
  private Node biographyPage;
  @FXML
  private Node attributesPage;
  @FXML
  private Node skillsPage;
  @FXML
  private Node qualitiesPage;
  @FXML
  private Node cheatSheetPage;
  @FXML
  private Node magicPage;
  @FXML
  private Node adeptPage;
  @FXML
  private Node technomancerPage;
  @FXML
  private Node implantsPage;
  @FXML
  private Node armorPage;
  @FXML
  private Node weaponsPage;
  @FXML
  private Node gearPage;
  @FXML
  private Node vehiclePage;
  @FXML
  private Node lifestylePage;
  @FXML
  private Node contactsPage;
  @FXML
  private Node logPage;
  @FXML
  private VBox cyberwareContainer;
  @FXML
  private VBox lifestyleContainer;
  @FXML
  private VBox armorContainer;
  @FXML
  private VBox weaponContainer;
  @FXML
  private VBox gearContainer;
  @FXML
  private VBox vehicleContainer;
  @FXML
  private VBox knowledgeSkillsContainer;
  private @Nullable Character character;
  private @NonNull Consumer<Character> onCharacterReplaced = _ -> { };
  private final @NonNull TabServices services =
      new TabServices(() -> nameLabel.getScene().getWindow(), this::onLogChanged, this::currentRuleOptions);
  private final @NonNull IncrementWiring wiring = new IncrementWiring(this);

  // Tab-Builder: werden in initialize() erzeugt, sobald die FXML-Container injiziert sind.
  @SuppressWarnings("NullAway.Init")
  private AttributeTabBuilder attributeTab;
  @SuppressWarnings("NullAway.Init")
  private SkillTabBuilder skillTab;
  @SuppressWarnings("NullAway.Init")
  private QualityTabBuilder qualityTab;
  @SuppressWarnings("NullAway.Init")
  private ContactTabBuilder contactTab;
  @SuppressWarnings("NullAway.Init")
  private CheatSheetTabBuilder cheatSheetTab;
  @SuppressWarnings("NullAway.Init")
  private BiographyTabBuilder biographyTab;
  @SuppressWarnings("NullAway.Init")
  private MagicTabBuilder magicTabBuilder;
  @SuppressWarnings("NullAway.Init")
  private AdeptTabBuilder adeptTabBuilder;
  @SuppressWarnings("NullAway.Init")
  private TechnomancerTabBuilder technomancerTabBuilder;
  @SuppressWarnings("NullAway.Init")
  private InitiationTabBuilder initiationTab;
  @SuppressWarnings("NullAway.Init")
  private CyberwareTabBuilder cyberwareTab;
  @SuppressWarnings("NullAway.Init")
  private StreetGearTabBuilder streetGear;
  @SuppressWarnings("NullAway.Init")
  private LifestyleTabBuilder lifestyleTab;
  @SuppressWarnings("NullAway.Init")
  private VehicleTabBuilder vehicleTab;
  @SuppressWarnings("NullAway.Init")
  private LogTabBuilder logTab;
  @SuppressWarnings("NullAway.Init")
  private SectionNavigator navigator;
  /** Seite des Status als fester Bereich (Einstellung „Status statisch anzeigen“). */
  private final @NonNull ScrollPane statusPage = new ScrollPane();
  /** Slide-Panel mit dem Status; erst nach {@link #configureStatus} vorhanden. */
  private @Nullable SlidePanel slidePanel;
  private boolean statusStatic;

  @FXML
  public void initialize() {
    attributeTab = new AttributeTabBuilder(attributeGridHost, wiring, this);
    skillTab = new SkillTabBuilder(skillToolbar, skillsScroll, skillsContainer, knowledgeSkillsContainer, this,
        wiring);
    qualityTab = new QualityTabBuilder(qualitiesContainer, this);
    contactTab = new ContactTabBuilder(contactsContainer, this, wiring);
    cheatSheetTab = new CheatSheetTabBuilder(cheatSheetContainer);
    biographyTab = new BiographyTabBuilder(biographyContainer, this);
    magicTabBuilder = new MagicTabBuilder(magicContainer, this);
    adeptTabBuilder = new AdeptTabBuilder(adeptContainer, this, wiring);
    technomancerTabBuilder = new TechnomancerTabBuilder(technomancerContainer, this, wiring);
    initiationTab = new InitiationTabBuilder(initiationContainer, this);
    cyberwareTab = new CyberwareTabBuilder(cyberwareContainer, this);
    lifestyleTab = new LifestyleTabBuilder(lifestyleContainer, this);
    streetGear = new StreetGearTabBuilder(armorContainer, weaponContainer, gearContainer, this);
    vehicleTab = new VehicleTabBuilder(vehicleContainer, this);
    logTab = new LogTabBuilder(karmaTable, nuyenTable, karmaTotalLabel, nuyenTotalLabel, this);

    // Kosten des Metatyps in der Einheit der Erschaffungsart des gezeigten Charakters (ADR-079)
    MetatypeListCell.install(metatypeBox, () -> character == null ? "BP" : character.getCreationMethod().getUnit());
    metatypeBox.valueProperty().addListener((_, old, newVal) -> {
      if (character == null || newVal == null || old == null || newVal.equals(character.getMetatype())) {
        return;
      }
      List<CharacterQuality> removed = character.setMetatype(newVal);
      if (!removed.isEmpty()) {
        services.warn("Qualities entfernt", "Passen nicht zu %s: %s".formatted(newVal.name(),
            removed.stream().map(CharacterQuality::displayName).collect(Collectors.joining(", "))));
      }
      // Metavarianten bringen angeborene Qualities mit Wirkungen (Attribute, Lebensstil, Pools): alles neu bauen
      onQualitiesChanged();
    });

    navigator = new SectionNavigator(contentHost, sectionPages());
    navigator.setShown(CharacterSection.STATUS, false);
    rootPane.setLeft(navigator.node());
  }

  /**
   * Legt fest, wo der Status erscheint: im Slide-Panel mit schwebendem Knopf an {@code buttonPosition} oder, bei
   * {@code statusStatic}, als oberster Bereich unter „Charakter“. Einmal vor {@link #setCharacter} aufzurufen; danach
   * schaltet {@link #setStatusStatic} um.
   */
  public void configureStatus(boolean statusStatic, @NonNull FloatingButtonPosition buttonPosition) {
    slidePanel = new SlidePanel(rootPane, FontAwesomeSolid.HEARTBEAT, "Status (zum Verschieben ziehen)",
        buttonPosition);
    setStatusStatic(statusStatic);
  }

  /** Der Charakterbogen samt Slide-Panel, so wie er ins Hauptfenster gehört. */
  public @NonNull Node node() {
    return slidePanel().node();
  }

  private @NonNull SlidePanel slidePanel() {
    return Objects.requireNonNull(slidePanel, "configureStatus wurde nicht aufgerufen");
  }

  /** Inhalte des Bereichs „Cheat-Sheet“ (Anzeige-Einstellung, ADR-065); wirken beim nächsten Aufbau des Bereichs. */
  public void setCheatSheetItems(@NonNull Set<CheatSheetItem> cheatSheetItems) {
    cheatSheetTab.setItems(cheatSheetItems);
  }

  /** Kostenspalte der +/−-Zeilen ein- oder ausblenden; wirkt beim nächsten Neuaufbau der Tabs. */
  public void setCostColumnShown(boolean shown) {
    wiring.setCostColumnShown(shown);
  }

  public boolean isStatusStatic() {
    return statusStatic;
  }

  /** Zeigt den Status sofort als festen Bereich oder im Slide-Panel. */
  public void setStatusStatic(boolean statusStatic) {
    this.statusStatic = statusStatic;
    slidePanel().setAvailable(!statusStatic);
    navigator.setShown(CharacterSection.STATUS, statusStatic);
    if (statusStatic) {
      navigator.select(CharacterSection.STATUS);
    }
    updateSummary();
  }

  /**
   * Aktualisiert, was den ganzen Charakter zusammenfasst: Fußzeile ({@link FooterText}, rot bei überzogener Erschaffung)
   * und Status-Übersicht dort, wo sie gerade angezeigt wird. Einzige Stelle dafür; {@link #refreshRows()} ruft sie auf,
   * Pfade ohne Zeilen-Refresh direkt.
   */
  private void updateSummary() {
    if (character == null) {
      return;
    }
    // Spielleiter-Modus bei der Erschaffung (ADR-070): die Tabs haben vor der Gutschrift gelesen, einmal neu aufbauen
    if (character.consumeGmCredit()) {
      rebuild();
    }
    footerLabel.setText(FooterText.of(character));
    setWarnStyle(footerLabel, character.isCreationOverspent());
    Node overview = StatusOverviewBuilder.build(character, services(), this::refreshRows);
    if (statusStatic) {
      statusPage.setContent(overview);
    } else {
      slidePanel().setContent(overview);
    }
  }

  /** Die Seite je Bereich in der Reihenfolge von {@link CharacterSection}. */
  private @NonNull Map<CharacterSection, Node> sectionPages() {
    statusPage.setFitToWidth(true);
    statusPage.getStyleClass().add("attr-scroll");
    statusPage.setPadding(new Insets(12, 36, 24, 36));
    Map<CharacterSection, Node> pages = new EnumMap<>(CharacterSection.class);
    pages.put(CharacterSection.STATUS, statusPage);
    pages.put(CharacterSection.BIOGRAPHY, biographyPage);
    pages.put(CharacterSection.ATTRIBUTES, attributesPage);
    pages.put(CharacterSection.SKILLS, skillsPage);
    pages.put(CharacterSection.QUALITIES, qualitiesPage);
    pages.put(CharacterSection.CHEAT_SHEET, cheatSheetPage);
    pages.put(CharacterSection.MAGIC, magicPage);
    pages.put(CharacterSection.ADEPT, adeptPage);
    pages.put(CharacterSection.TECHNOMANCER, technomancerPage);
    pages.put(CharacterSection.INITIATION, initiationPage);
    pages.put(CharacterSection.SUBMERSION, initiationPage);
    pages.put(CharacterSection.IMPLANTS, implantsPage);
    pages.put(CharacterSection.LIFESTYLE, lifestylePage);
    pages.put(CharacterSection.ARMOR, armorPage);
    pages.put(CharacterSection.WEAPONS, weaponsPage);
    pages.put(CharacterSection.GEAR, gearPage);
    pages.put(CharacterSection.VEHICLES, vehiclePage);
    pages.put(CharacterSection.CONTACTS, contactsPage);
    pages.put(CharacterSection.LOG, logPage);
    return pages;
  }

  /**
   * Blendet die Bereiche von Magie & Resonanz nach den Gaben ein, in beiden Modi (ADR-092): Magie ({@link
   * Character#isMagician()}), Adeptenkräfte ({@link Character#hasAdeptPowers()}), Initiation bei Magie (nicht beim
   * Drake ohne magische Gabe, RK S. 79; der Grund steht in den Status-Hinweisen), Technomancer ({@link
   * Character#hasResonance()}) und Wandlung bei Resonanz. Initiation und Wandlung teilen sich eine Seite. Magieradepten
   * nutzen Magie und Adeptenkräfte zugleich.
   */
  private void syncSpecialSections() {
    if (character == null) {
      return;
    }
    navigator.setShown(CharacterSection.MAGIC, character.isMagician());
    navigator.setShown(CharacterSection.ADEPT, character.hasAdeptPowers());
    navigator.setShown(CharacterSection.TECHNOMANCER, character.hasResonance());
    TechniqueKind initiationKind = character.getInitiation().getKind();
    navigator.setShown(CharacterSection.INITIATION,
        initiationKind == TechniqueKind.METAMAGIC && character.getDrakeMagicProblem() == null);
    navigator.setShown(CharacterSection.SUBMERSION, initiationKind == TechniqueKind.ECHO);
  }

  /** Wird aufgerufen, wenn „Rückgängig“ den Charakter durch den früheren Stand ersetzt (Hauptfenster übernimmt ihn). */
  public void setOnCharacterReplaced(@NonNull Consumer<Character> onCharacterReplaced) {
    this.onCharacterReplaced = onCharacterReplaced;
  }

  /** Zeigt einen neu geladenen oder angelegten Charakter; ein Verlauf zu einem früheren Charakter gilt nicht mehr. */
  public void setCharacter(@NonNull Character character) {
    services.undoHistory().clear();
    showCharacter(character);
  }

  /**
   * Nimmt die letzte Karma- bzw. Nuyen-Buchung der Sitzung zurück (ADR-058): Rückfrage, dann wird der Stand vor der
   * Buchung wiederhergestellt; auch Änderungen ohne Buchung seitdem gehen verloren.
   */
  @FXML
  private void onUndo() {
    Character current = character;
    if (current == null) {
      return;
    }
    LogEntry entry = services.undoHistory().undoableEntry(current);
    if (entry == null) {
      return;
    }
    if (!services.confirmYesNo("Rückgängig", "„%s“ (%s) rückgängig machen?".formatted(entry.description(),
            services.undoHistory().lastAmountText()),
        "Der Charakter wird auf den Stand vor dieser Buchung zurückgesetzt. Auch alles, was seitdem ohne Buchung "
            + "geändert wurde (Schaden, Edge, Notizen …), geht dabei verloren.")) {
      return;
    }
    Character restored = services.undoHistory().undo(current);
    restored.setGmMode(current.isGmMode()); // nie gespeichert, also auch nicht im gemerkten Stand
    // Einstellungen sind keine Buchung: die aktuellen Regeln bleiben, auch wenn der gemerkte Stand ältere hat
    restored.getRuleOptions().copyFrom(current.getRuleOptions());
    showCharacter(restored);
    onCharacterReplaced.accept(restored);
  }

  /** Baut den ganzen Charakterbogen neu auf, z.B. nach geänderten Einstellungen (Zahlenformat, Regeln). */
  public void rebuild() {
    if (character == null) {
      return;
    }
    showCharacter(character);
  }

  /**
   * Schaltet den Spielleiter-Modus des angezeigten Charakters (ADR-060) und baut die Ansicht neu auf, weil die
   * +/−-Zeilen beim Aufbau verdrahtet werden; der Verlauf für Rückgängig bleibt.
   */
  public void setGmMode(boolean on) {
    if (character == null) {
      return;
    }
    character.setGmMode(on);
    showCharacter(character);
  }

  private void updateUndoButton() {
    undoBtn.setDisable(character == null || services.undoHistory().undoableEntry(character) == null);
  }

  private void showCharacter(@NonNull Character character) {
    this.character = character;
    attributeTab.setCharacter(character);
    skillTab.setCharacter(character);
    qualityTab.setCharacter(character);
    contactTab.setCharacter(character);
    cheatSheetTab.setCharacter(character);
    biographyTab.setCharacter(character);
    magicTabBuilder.setCharacter(character);
    adeptTabBuilder.setCharacter(character);
    technomancerTabBuilder.setCharacter(character);
    initiationTab.setCharacter(character);
    cyberwareTab.setCharacter(character);
    logTab.setCharacter(character);
    nameLabel.setText(character.getName());
    fillMetatypeBox(character);
    updateNuyenBpDisplay();
    logTab.update();
    updateUndoButton();
    updateModeDisplay();
    buildQualitiesTab();
    biographyTab.build();
    magicTabBuilder.build();
    adeptTabBuilder.build();
    technomancerTabBuilder.build();
    initiationTab.build();
    cyberwareTab.build();
    buildStreetGearTabs();
  }

  /**
   * Baut den Straßenausrüstung-Tab über {@link StreetGearTabBuilder} und den Tab "Fahrzeuge &amp;
   * Drohnen" über {@link VehicleTabBuilder} neu auf.
   */
  private void buildStreetGearTabs() {
    if (character == null) {
      return;
    }
    lifestyleTab.build(character);
    streetGear.build(character);
    vehicleTab.build(character);
  }

  // ── Rückmeldungen der Tabs (CharacterTabHost) ─────────────

  @Override
  public @NonNull TabServices services() {
    return services;
  }


  @Override
  public void onNameChanged() {
    if (character != null) {
      nameLabel.setText(character.getName());
    }
    updateSummary();
  }

  @Override
  public void onBpChanged() {
    updateSummary();
  }

  /** Regel-Einstellungen des offenen Charakters für die Auswahldialoge, {@code null} ohne Charakter. */
  private @Nullable RuleOptions currentRuleOptions() {
    if (character == null) {
      return null;
    }
    return character.getRuleOptions();
  }

  @Override
  public void onLogChanged() {
    logTab.update();
    contactTab.refresh(); // Straßenruf hängt am verdienten Karma
    updateSummary();
    updateUndoButton();
  }

  @Override
  public void onNuyenSpentChanged() {
    updateNuyenBpDisplay();
    updateSummary();
  }

  @Override
  public void onQualitiesChanged() {
    buildQualitiesTab();
    attributeTab.build();
    skillTab.build();
    if (character != null) {
      lifestyleTab.build(character); // Treuhandfonds legt den Lebensstil fest (RK S. 107)
      streetGear.build(character); // natürliche Waffen aus Gaben (RK S. 118–123)
    }
    cyberwareTab.build();
    adeptTabBuilder.build();
    contactTab.build(); // Mafiasoldat bringt eine Connection, Feinde ergeben das Handicap Feind (RK S. 106, 110)
    refreshRows();
  }

  /**
   * Baut den Bereich Gaben &amp; Handicaps neu und blendet Magie, Adeptenkräfte, Initiation, Technomancer und Wandlung
   * passend ein (ADR-092).
   */
  private void buildQualitiesTab() {
    qualityTab.build();
    syncSpecialSections();
  }

  /**
   * Adeptenkräfte wirken auf Attribute (Aug-Spalte), Fertigkeitspools, Initiative, Zustandsmonitor und Schutz: diese
   * Tabs und den Kräfte-Tab selbst neu bauen, dann alle Zeilen neu bewerten (Rüstungskopf, Fertigkeitssperren).
   */
  @Override
  public void onAdeptPowersChanged() {
    adeptTabBuilder.build();
    attributeTab.build();
    skillTab.build();
    cheatSheetTab.build();
    refreshRows();
  }

  /** Der Grad hebt das Maximum von Magie bzw. Resonanz (Attribute); Karma und Status ziehen nach. */
  @Override
  public void onInitiationChanged() {
    attributeTab.build();
    refreshRows();
  }

  @Override
  public void onImplantsChanged() {
    // Implantate wirken auf Essenz, Attribute, Würfelpools, Initiative, Zustandsmonitor, Panzerung und Waffen
    // (Cyber-Nahkampfwaffen, auch in Cybergliedmaßen).
    attributeTab.build();
    skillTab.build();
    cheatSheetTab.build();
    if (character != null) {
      streetGear.rebuildWeapons(character);
    }
    updateNuyenBpDisplay();
    refreshRows();
  }

  /**
   * Rüstung wirkt auf Attribute (Aug-Spalte durch Behinderung), die Waffen aus Rüstung (Schilde, Schockstreifen),
   * Status und Restgeld; die Fertigkeitspools (Schild-Malus) zieht {@link #refreshRows()} nach.
   */
  @Override
  public void onArmorChanged() {
    attributeTab.build();
    if (character != null) {
      streetGear.rebuildWeapons(character);
    }
    updateNuyenBpDisplay();
    refreshRows();
  }

  @Override
  public void refreshRows() {
    updateSummary();
    attributeTab.refresh();
    skillTab.refresh();
    qualityTab.refresh();
    contactTab.refresh();
    cheatSheetTab.refresh();
    adeptTabBuilder.refresh();
    magicTabBuilder.refresh();
    technomancerTabBuilder.refresh();
    initiationTab.build(); // klein; zieht die Warnung „Grad über Magie“ nach, wenn sich Magie/Resonanz ändert
    streetGear.refresh();
    vehicleTab.refresh();
  }

  /**
   * Füllt die Metatyp-Auswahl mit {@link Character#getSelectableMetatypes()}. Das Neufüllen löst keinen Wechsel aus:
   * Die Box behält ihren Wert, und der Listener übergeht den unveränderten Metatyp.
   */
  private void fillMetatypeBox(@NonNull Character shown) {
    metatypeBox.getItems().setAll(shown.getSelectableMetatypes());
    metatypeBox.setValue(shown.getMetatype());
  }

  private void updateNuyenBpDisplay() {
    if (character == null) {
      return;
    }
    int bp = character.getNuyenBP();
    nuyenBpValueLabel.setText(bp + " " + character.getCreationMethod().getUnit() + " ("
        + Numbers.nuyen(character.getResourceNuyen()) + ")");
    nuyenBpMinusBtn.setDisable(bp <= 0);
    nuyenBpPlusBtn.setDisable(bp >= character.getMaxNuyenBp()
        || (character.getRemainingCreationPoints() <= 0 && !character.isGmMode()));
  }

  @FXML
  private void onNuyenBpMinus() {
    if (character == null) {
      return;
    }
    character.setNuyenBP(character.getNuyenBP() - 1);
    updateNuyenBpDisplay();
    refreshRows();
  }

  @FXML
  private void onNuyenBpPlus() {
    if (character == null) {
      return;
    }
    character.setNuyenBP(character.getNuyenBP() + 1);
    updateNuyenBpDisplay();
    refreshRows();
  }

  /**
   * Schließt die Charaktererschaffung ab. Hinderungsgründe aus {@link Character#getFinalizeProblems()} (überzogene BP, negatives Restgeld) brechen mit einer
   * Warnung ab; sonst zeigt der Abschlussdialog den Startkapital-Wurf nach Lebensstil (GRW S. 114), gebucht wird über
   * {@link Character#finalizeCreation(int)}.
   */
  @FXML
  private void onFinalize() {
    Character ch = this.character;
    if (ch == null) {
      return;
    }
    List<String> problems = ch.getFinalizeProblems();
    if (!problems.isEmpty()) {
      services.warn("Abschluss nicht möglich", String.join("\n", problems));
      return;
    }
    try {
      DialogHandle dialog = services.openDialog("FinalizeDialog.fxml", "Charakter abschließen");
      FinalizeDialogController ctrl = dialog.loader().getController();
      ctrl.setStage(dialog.stage());
      ctrl.setCharacter(ch);
      dialog.stage().showAndWait();

      ctrl.getResult().ifPresent(diceSum -> {
        ch.finalizeCreation(diceSum);
        services.undoHistory().clear(); // der Abschluss der Erschaffung ist nicht rückgängig zu machen
        updateModeDisplay();
        logTab.update();
      });
    } catch (IOException _) {
      services.showDialogLoadError();
    }
  }

  /**
   * Startkarma der Karma-Erschaffung im Kopf (nur bei der Erschaffung); „Ändern“ nur im Spielleiter-Modus, sonst
   * gesperrt mit Grund (RK S. 44: die Spielleitung legt es fest).
   */
  private void updateStartKarmaDisplay() {
    if (character == null) {
      return;
    }
    boolean shown = character.isKarmaCreation() && !character.isCreated();
    startKarmaBox.setVisible(shown);
    startKarmaBox.setManaged(shown);
    startKarmaLabel.setText(Numbers.integer(character.getStartKarma()) + " Karma");
    boolean gm = character.isGmMode();
    startKarmaBtn.pseudoClassStateChanged(BLOCKED, !gm);
    startKarmaBtn.setTooltip(new Tooltip(gm ? "Startkarma ändern (RK S. 44)"
        : "Nur im Spielleiter-Modus (RK S. 44: die Spielleitung legt es fest)"));
  }

  @FXML
  private void onChangeStartKarma() {
    if (character == null) {
      return;
    }
    if (!character.isGmMode()) {
      services.warn("Startkarma", "Das Startkarma legt die Spielleitung fest; ändern im Spielleiter-Modus (RK S. 44).");
      return;
    }
    TextInputDialog dialog = new TextInputDialog(String.valueOf(character.getStartKarma()));
    dialog.getDialogPane().getButtonTypes().setAll(DialogButtons.OK, DialogButtons.CANCEL);
    TabServices.applyDialogStyle(dialog);
    dialog.setTitle("Startkarma");
    dialog.setHeaderText("Startkarma der Karma-Erschaffung (typisch 750, RK S. 44)");
    dialog.setContentText("Karma:");
    Character shown = character;
    dialog.showAndWait().map(String::strip).ifPresent(text -> {
      try {
        // die Spanne prüft das Modell; eine ungültige Eingabe meldet es mit IllegalArgumentException
        shown.setStartKarma(Integer.parseInt(text));
      } catch (IllegalArgumentException _) {
        services.warn("Startkarma", "Bitte eine Zahl zwischen %s und %s angeben.".formatted(
            Numbers.integer(StartKarma.MIN), Numbers.integer(StartKarma.MAX)));
        return;
      }
      updateStartKarmaDisplay();
      onBpChanged();
      refreshRows();
    });
  }

  private void updateModeDisplay() {
    if (character == null) {
      return;
    }
    boolean career = character.isCreated();

    updateSummary();
    gmBanner.setVisible(character.isGmMode());
    gmBanner.setManaged(character.isGmMode());
    finalizeBtn.setVisible(!career);
    finalizeBtn.setManaged(!career);
    undoBtn.setVisible(career);
    undoBtn.setManaged(career);
    updateUndoButton();
    nuyenBpBox.setVisible(!career);
    nuyenBpBox.setManaged(!career);
    updateStartKarmaDisplay();
    metatypeBox.setVisible(!career);
    metatypeBox.setManaged(!career);
    metatypeLabelCareer.setVisible(career);
    metatypeLabelCareer.setManaged(career);
    if (career) {
      metatypeLabelCareer.setText(character.getMetatype().name());
    }

    attributeTab.build();
    skillTab.build();
    buildQualitiesTab();
    contactTab.build();
    cheatSheetTab.build();
    biographyTab.build();
    magicTabBuilder.build();
    adeptTabBuilder.build();
    technomancerTabBuilder.build();
    initiationTab.build();
    cyberwareTab.build();
    buildStreetGearTabs();
  }

  @FXML
  private void onAddKarma() {
    if (character == null) {
      return;
    }
    Optional<LogEntry> result = logTab.openEntryDialog("Karma-Eintrag hinzufügen");
    if (result.isEmpty()) {
      return;
    }
    services.bookKarma(character, result.get());
    refreshRows();
  }

  @FXML
  private void onAddNuyen() {
    if (character == null) {
      return;
    }
    Optional<LogEntry> result = logTab.openEntryDialog("Nuyen-Eintrag hinzufügen");
    if (result.isEmpty()) {
      return;
    }
    services.bookNuyen(character, result.get());
  }

}