package de.shalorian.chummer.samples;

import de.shalorian.chummer.model.character.Character;
import de.shalorian.chummer.model.character.Contact;
import de.shalorian.chummer.model.character.armor.Armor;
import de.shalorian.chummer.model.character.armor.ArmorDataLoader;
import de.shalorian.chummer.model.character.contact.ContactKind;
import de.shalorian.chummer.model.character.creation.CreationMethod;
import de.shalorian.chummer.model.character.lifestyle.Lifestyle;
import de.shalorian.chummer.model.character.lifestyle.LifestyleArrears;
import de.shalorian.chummer.model.character.lifestyle.LifestyleCategory;
import de.shalorian.chummer.model.character.lifestyle.LifestyleGrade;
import de.shalorian.chummer.model.character.lifestyle.LifestyleHotel;
import de.shalorian.chummer.model.character.lifestyle.LifestyleLevel;
import de.shalorian.chummer.model.character.lifestyle.LifestyleQualityDataLoader;
import de.shalorian.chummer.model.character.contact.Enemy;
import de.shalorian.chummer.model.character.contact.GroupModifier;
import de.shalorian.chummer.model.character.contact.NetworkType;
import de.shalorian.chummer.model.character.metatype.MetatypeDataLoader;
import de.shalorian.chummer.model.character.LogCategory;
import de.shalorian.chummer.model.character.LogEntry;
import de.shalorian.chummer.model.character.attribute.AttributeType;
import de.shalorian.chummer.model.character.cyberware.Cyberware;
import de.shalorian.chummer.model.character.cyberware.CyberwareDataLoader;
import de.shalorian.chummer.model.character.cyberware.CyberwareGrade;
import de.shalorian.chummer.model.character.gear.Gear;
import de.shalorian.chummer.model.character.gear.GearDataLoader;
import de.shalorian.chummer.model.character.initiation.TechniqueDataLoader;
import de.shalorian.chummer.model.character.option.RuleOptions;
import de.shalorian.chummer.model.character.quality.ManicPhase;
import de.shalorian.chummer.model.character.quality.QualityDataLoader;
import de.shalorian.chummer.model.character.skill.KnowledgeSkillCategory;
import de.shalorian.chummer.model.character.spirit.Spirit;
import de.shalorian.chummer.model.character.spirit.SpiritDataLoader;
import de.shalorian.chummer.model.character.vehicle.Vehicle;
import de.shalorian.chummer.model.npc.NpcCombatant;
import de.shalorian.chummer.model.npc.NpcGroup;
import de.shalorian.chummer.model.npc.NpcTemplateLoader;
import de.shalorian.chummer.model.template.ArchetypeLoader;
import de.shalorian.chummer.model.template.ArchetypeTemplate;
import de.shalorian.chummer.persistence.CharacterStore;
import de.shalorian.chummer.persistence.NpcGroupStore;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Erzeugt die Testfälle des Beta-Menüs (ADR-063) nach {@code src/test/resources/samples}: Charaktere und eine
 * Schergengruppe in Zuständen, die die Archetypen nicht abdecken (Karriere mit Log, Initiation, Wandlung, Rigger-Ausbau,
 * überzogene Erschaffung, alle Regel-Einstellungen, Kampfzustand). Läuft von Hand über {@code ./gradlew generateSamples},
 * nicht im Build; die Dateien werden eingecheckt. Adept und Cyberglieder deckt das Beta-Menü über die Archetypen
 * Pistolero-Adeptin und Straßensamurai ab.
 */
public final class GenerateSamples {

  private static final LocalDate DATE = LocalDate.of(2072, 3, 1);

  private GenerateSamples() {
  }

  /** Schreibt alle Testfälle in den Ordner aus dem ersten Argument. */
  public static void main(String[] args) throws IOException {
    File dir = new File(args[0]);
    if (!dir.isDirectory() && !dir.mkdirs()) {
      throw new IOException("Ordner nicht anlegbar: " + dir);
    }
    for (Map.Entry<String, Character> sample : characters().entrySet()) {
      CharacterStore.save(sample.getValue(), new File(dir, sample.getKey() + ".json"));
    }
    NpcGroupStore.save(groupInCombat(), new File(dir, "schergengruppe-im-kampf.json"));
    System.out.println("Testfälle geschrieben nach " + dir.getAbsolutePath());
  }

  /** Die Charakter-Testfälle nach Dateiname (ohne Endung). */
  static Map<String, Character> characters() {
    Map<String, Character> samples = new LinkedHashMap<>();
    samples.put("karriere-mit-log", careerWithLog());
    samples.put("initiierter-magier", initiate());
    samples.put("technomancer-mit-wandlung", submerged());
    samples.put("rigger-ausbau", rigger());
    samples.put("ueberzogene-erschaffung", overspent());
    samples.put("alle-regel-einstellungen", allRules());
    samples.put("metavariante-haruman", metavariant());
    samples.put("wechselbalg-drake", changelingDrake());
    samples.put("connections-feinde", connectionsAndEnemies());
    samples.put("lebensstil-erweitert", advancedLifestyle());
    samples.put("zwei-lebensstile", twoLifestyles());
    samples.put("karma-erschaffung", karmaCreation());
    samples.put("metagenetik-wirkungen", metageneticEffects());
    samples.put("hotel-und-unterschlupf", hotelAndHideout());
    return samples;
  }

  private static Character archetype(String name) {
    ArchetypeTemplate template = Objects.requireNonNull(ArchetypeLoader.findByName(name), name);
    return template.create();
  }

  private static void karma(Character c, LogCategory category, String text, int amount) {
    c.addKarmaEntry(new LogEntry(text, amount, DATE, category));
  }

  /**
   * Straßensamurai nach drei Runs: Karma und Nuyen aus Aufträgen, je eine Buchung für Attribut, Fertigkeit, Gabe und
   * Kontakt, Kauf, Verkauf und Lebensstil (Magie/Resonanz buchen die Testfälle Initiierter Magier und Technomancer).
   */
  private static Character careerWithLog() {
    Character c = archetype("Straßensamurai");
    c.setName("Karriere mit Log");
    c.finalizeCreation(10, DATE);
    karma(c, LogCategory.MANUAL, "Run: Hafenauftrag", 20);
    karma(c, LogCategory.MANUAL, "Run: Konzernextraktion", 30);
    c.getAttribute(AttributeType.INT).setValue(4);
    karma(c, LogCategory.ATTRIBUTE, "Intuition 3 → 4", -20);
    c.getSkill("Pistolen").setRating(5);
    karma(c, LogCategory.SKILL, "Pistolen 4 → 5", -10);
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("Fotografisches Gedächtnis")), false);
    karma(c, LogCategory.QUALITY, "Fotografisches Gedächtnis", -20);
    c.addContact("Waffenhändler", null);
    karma(c, LogCategory.CONTACT, "Kontakt Waffenhändler", -2);
    c.addNuyenEntry(new LogEntry("Run: Hafenauftrag", 6000, DATE, LogCategory.MANUAL));
    Gear medkit = new Gear(Objects.requireNonNull(GearDataLoader.findByName("Medkit")), 4);
    c.getEquipment().addGear(medkit);
    c.addNuyenEntry(new LogEntry("Medkit (Stufe 4)", -400, DATE, LogCategory.PURCHASE));
    Gear sold = c.getEquipment().getGear().stream().filter(g -> g.getData().name().equals("AR-Handschuhe"))
        .findFirst().orElseThrow();
    c.getEquipment().removeGear(sold);
    c.addNuyenEntry(new LogEntry("AR-Handschuhe verkauft", 75, DATE, LogCategory.SALE));
    c.addNuyenEntry(new LogEntry("Lebensstil, 1 Monat", -2000, DATE, LogCategory.LIFESTYLE));
    return c;
  }

  /** Kampfmagier mit Initiatengrad 1, Metamagie, gebundenem Kraftfokus und gebundenem Geist. */
  private static Character initiate() {
    Character c = archetype("Kampfmagier");
    c.setName("Initiierter Magier");
    c.finalizeCreation(6, DATE);
    karma(c, LogCategory.MANUAL, "Karma aus Runs", 40);
    int initiationCost = c.getInitiation().getNextGradeKarmaCost();
    c.getInitiation().raiseGrade();
    karma(c, LogCategory.MAGIC_RESONANCE, "Initiation Grad 1", -initiationCost);
    c.getInitiation().learn(Objects.requireNonNull(TechniqueDataLoader.findByName("Zentrierung")));
    Gear focus = new Gear(Objects.requireNonNull(GearDataLoader.findByName("Kraftfokus")), 1);
    c.getEquipment().addGear(focus);
    c.getFoci().bind(focus);
    karma(c, LogCategory.MAGIC_RESONANCE, "Kraftfokus binden", -c.getFoci().getBindingKarma(focus));
    c.getSpirits().add(new Spirit(Objects.requireNonNull(SpiritDataLoader.findByName("Feuergeist")), 4, 2, true));
    return c;
  }

  /** Technomancer mit Wandlung, Echo und registriertem Sprite. */
  private static Character submerged() {
    Character c = archetype("Technomancer");
    c.setName("Technomancer mit Wandlung");
    c.finalizeCreation(8, DATE);
    karma(c, LogCategory.MANUAL, "Karma aus Runs", 30);
    int submersionCost = c.getInitiation().getNextGradeKarmaCost();
    c.getInitiation().raiseGrade();
    karma(c, LogCategory.MAGIC_RESONANCE, "Wandlung Grad 1", -submersionCost);
    c.getInitiation().learn(Objects.requireNonNull(TechniqueDataLoader.findByName("Firewall-Upgrade")));
    c.getSpirits().add(new Spirit(Objects.requireNonNull(SpiritDataLoader.findByName("Kurier-Sprite")), 3, 2, true));
    return c;
  }

  /** Drohnenrigger mit Riggeradaption im Step-Van und Matrix-Modulen in einer Drohne. */
  private static Character rigger() {
    Character c = archetype("Drohnenrigger");
    c.setName("Rigger-Ausbau");
    Vehicle van = c.getEquipment().getVehicles().getFirst();
    van.installRiggerAdapter();
    Vehicle doberman = c.getEquipment().getVehicles().stream()
        .filter(v -> v.getData().name().startsWith("GM-Nissan Doberman")).findFirst().orElseThrow();
    doberman.addMatrixUpgrade(new Gear(Objects.requireNonNull(GearDataLoader.findByName("Prozessor-Modul")), 4));
    doberman.addMatrixUpgrade(new Gear(Objects.requireNonNull(GearDataLoader.findByName("Signal-Modul")), 4));
    return c;
  }

  /** Chamäleon mit zu vielen BP, zu teurer Ausrüstung und Essenz unter 0: alle drei Warnungen der Erschaffung. */
  private static Character overspent() {
    Character c = archetype("Chamäleon");
    c.setName("Überzogene Erschaffung");
    c.setNuyenBP(15);
    c.getImplants().add(new Cyberware(Objects.requireNonNull(CyberwareDataLoader.findByName("Reflexbooster")),
        CyberwareGrade.STANDARD, 3));
    c.getImplants().add(new Cyberware(Objects.requireNonNull(CyberwareDataLoader.findByName("Kunstmuskeln")),
        CyberwareGrade.STANDARD, 2));
    Gear sins = new Gear(Objects.requireNonNull(GearDataLoader.findByName("Gefälschte SIN")), 6, 10, "Tarnidentität",
        null);
    c.getEquipment().addGear(sins);
    c.getSkill("Pistolen").setRating(4);
    return c;
  }

  /** Geheimagent mit allen Regel-Einstellungen an und einem Zusatzband-Kürzel. */
  private static Character allRules() {
    Character c = archetype("Geheimagent");
    c.setName("Alle Regel-Einstellungen");
    RuleOptions options = c.getRuleOptions();
    options.setLimbArmorAverage(true);
    options.setLateAwakening(true);
    options.setMissedLifestylePayments(true);
    options.setDecoupleAtCreation(true);
    options.setRemoveIncludedParts(true);
    options.setBookEnabled("SM", true);
    return c;
  }

  /**
   * Haruman (Zwerg-Metavariante, RK S. 75) mit Runner-Kompendium: angeborene Fähigkeiten, gekaufte metagenetische
   * Gabe Hellhörig und eine allgemeine RK-Gabe (ADR-073/074).
   */
  private static Character metavariant() {
    Character c = new Character("Metavariante Haruman", MetatypeDataLoader.find("Haruman"));
    c.getRuleOptions().setBookEnabled("RC", true);
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("Hellhörig")), false);
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("Katzenhaft")), false);
    c.getAttribute(AttributeType.AGI).setValue(5);
    c.getSkill("Klettern").setRating(3);
    c.getSkill("Infiltration").setRating(4);
    c.setNativeLanguage("Hindi");
    c.setNuyenBP(10);
    return c;
  }

  /**
   * Menschlicher Wechselbalg (Klasse I) und Gemeiner Drake mit Runner-Kompendium (RK S. 78, 80): Rahmen ausgeschöpft,
   * Drake außerhalb der 35 GP, Werte der Drake-Gestalt (ADR-075).
   */
  private static Character changelingDrake() {
    Character c = new Character("Wechselbalg und Drake", MetatypeDataLoader.find("Mensch"));
    c.getRuleOptions().setBookEnabled("RC", true);
    for (String name : List.of("Wechselbalg (Klasse I)", "Schnelligkeit", "Hellhörig", "Federn", "Drake (Gemeiner Drake)",
        "Katzenhaft")) {
      c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName(name), name), false);
    }
    c.getAttribute(AttributeType.BOD).setValue(4);
    c.getAttribute(AttributeType.STR).setValue(4);
    c.getSkill("Askennen").setRating(2);
    c.setNativeLanguage("Englisch");
    return c;
  }

  /**
   * Mafiasoldat mit Runner-Kompendium (RK S. 106, 132, 140): Syndikats-Connection, Gang als Gruppe (Beispiel S. 134),
   * virtuelles Netzwerk, zwei Feinde und Vendetta (ADR-076).
   */
  private static Character connectionsAndEnemies() {
    Character c = new Character("Connections und Feinde", MetatypeDataLoader.find("Mensch"));
    c.getRuleOptions().setBookEnabled("RC", true);
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("Mafiasoldat")), false);
    c.addContact("Spikes", "Gang im Viertel");
    Contact gang = c.getContacts().getLast();
    gang.setKind(ContactKind.GROUP);
    gang.setConnection(2);
    gang.setLoyalty(2);
    gang.setModifier(GroupModifier.MEMBERS, 4);
    gang.setModifier(GroupModifier.INFLUENCE, 1);
    c.addContact("Schattenforum", null);
    Contact forum = c.getContacts().getLast();
    forum.setKind(ContactKind.VIRTUAL);
    forum.setNetworkType(NetworkType.THEMATIC);
    forum.setModifier(GroupModifier.MATRIX, 2);
    Enemy rival = c.addEnemy("Konkurrenzfamilie", "Streit um ein Revier");
    rival.getConnection().setKind(ContactKind.GROUP);
    rival.getConnection().setConnection(3);
    rival.getConnection().setModifier(GroupModifier.MEMBERS, 2);
    rival.setEnmity(4);
    c.addEnemy("Ex-Partner", null).setEnmity(2);
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("Vendetta")), false);
    c.setNativeLanguage("Italienisch");
    return c;
  }

  /**
   * Hackerin mit erweitertem Lebensstil (RK S. 160–173): Kategorien wie Mitzy (12 LP), Lebensstilgaben, zwei
   * Mitbewohner, nach Abschluss ein nicht voll bezahlter Monat mit Schuld (ADR-077).
   */
  private static Character advancedLifestyle() {
    Character c = new Character("Lebensstil erweitert", MetatypeDataLoader.find("Mensch"));
    c.getRuleOptions().setBookEnabled("RC", true);
    c.getRuleOptions().setMissedLifestylePayments(true);
    Lifestyle lifestyle = c.getEquipment().getMainLifestyle();
    lifestyle.setLevel(LifestyleLevel.MIDDLE);
    lifestyle.setAdvanced(true);
    lifestyle.setGrade(LifestyleCategory.COMFORT, LifestyleGrade.SQUATTER);
    lifestyle.setGrade(LifestyleCategory.NEIGHBORHOOD, LifestyleGrade.LOW);
    for (String name : List.of("Freier Matrixzugang", "Fluchtweg", "Neugierige Nachbarn")) {
      lifestyle.addQuality(Objects.requireNonNull(LifestyleQualityDataLoader.findByName(name), name));
    }
    lifestyle.setRoommates(2);
    c.setNativeLanguage("Englisch");
    c.setNuyenBP(10);
    c.finalizeCreation(10, DATE);
    LifestyleArrears arrears = lifestyle.arrearsOutcome(2_000);
    c.lapseLifestyleMonth(lifestyle, arrears, Map.of(LifestyleCategory.ENTERTAINMENT, LifestyleGrade.LOW));
    return c;
  }

  /**
   * Zwei Lebensstile (RK S. 167, ADR-078): Wohnung Unterschicht als Hauptlebensstil, dazu ein erweiterter Unterschlupf
   * Oberschicht mit permanent gekaufter Unterhaltung (200.000 ¥, danach 6.000 ¥ im Monat); SIN-Mensch für 2W6 beim
   * Verkauf. Abgeschlossen, damit Verkauf, permanenter Kauf und Hauptlebensstil-Wechsel prüfbar sind.
   */
  private static Character twoLifestyles() {
    Character c = new Character("Zwei Lebensstile", MetatypeDataLoader.find("Mensch"));
    c.getRuleOptions().setBookEnabled("RC", true);
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("SIN-Mensch (normale SIN)")), false);
    c.getEquipment().getMainLifestyle().setLevel(LifestyleLevel.LOW);
    Lifestyle hideout = c.addLifestyle("Unterschlupf");
    hideout.setLevel(LifestyleLevel.HIGH);
    hideout.setAdvanced(true);
    hideout.buyPermanentCategory(LifestyleCategory.ENTERTAINMENT);
    c.setNativeLanguage("Englisch");
    c.setNuyenBP(50);
    c.finalizeCreation(10, DATE);
    return c;
  }

  /**
   * Karma-Erschaffung (RK S. 44–47, ADR-079): Mensch mit 750 Startkarma, noch in der Erschaffung und teilweise
   * ausgegeben (Attribute, Fertigkeiten, eine Gruppe, Wissen, Gabe/Handicap, Connection, 40 Karma in Nuyen), damit
   * Kosten, Grenzen und Abschluss mit Restkarma prüfbar sind.
   */
  private static Character karmaCreation() {
    Character c = new Character("Karma-Erschaffung", MetatypeDataLoader.find("Mensch"), CreationMethod.KARMA, 750);
    c.getRuleOptions().setBookEnabled("RC", true);
    c.getAttribute(AttributeType.AGI).setValue(4);
    c.getAttribute(AttributeType.REA).setValue(3);
    c.getAttribute(AttributeType.INT).setValue(3);
    Objects.requireNonNull(c.getSkill("Ausweichen")).setRating(3);
    Objects.requireNonNull(c.getSkill("Wahrnehmung")).setRating(2);
    c.raiseGroup("Feuerwaffen");
    c.raiseGroup("Feuerwaffen");
    c.setNativeLanguage("Englisch");
    c.addKnowledgeSkill("Gangs von Seattle", KnowledgeSkillCategory.STREET);
    c.getKnowledgeSkills().getLast().setRating(3);
    c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName("SIN-Mensch (normale SIN)")), false);
    c.addContact("Schieberin", null);
    c.getContacts().getLast().setConnection(3);
    c.getContacts().getLast().setLoyalty(2);
    c.setNuyenBP(40);
    return c;
  }

  /**
   * Gaben-Wirkungen (RK S. 110–127, ADR-080): Oni mit Klauen, Knochenlanzen und Dermalablagerungen unter einem
   * Gefütterten Mantel, dazu Geistige Behinderung 1 und Manisch-depressiv in der manischen Phase, damit Waffen, Schutz und
   * Würfelmali prüfbar sind.
   */
  private static Character metageneticEffects() {
    Character c = new Character("Metagenetik-Wirkungen", MetatypeDataLoader.find("Oni"));
    c.getRuleOptions().setBookEnabled("RC", true);
    for (String name : List.of("Klauen", "Knochenlanzen", "Dermalablagerungen", "Geistige Behinderung 1",
        "Manisch-depressiv")) {
      c.addQuality(Objects.requireNonNull(QualityDataLoader.findByName(name), name), false);
    }
    c.setManicPhase(ManicPhase.MANIC);
    c.getAttribute(AttributeType.STR).setValue(5);
    c.getEquipment().addArmor(new Armor(Objects.requireNonNull(ArmorDataLoader.findByName("Gefütterter Mantel"))));
    Objects.requireNonNull(c.getSkill("Waffenloser Kampf")).setRating(3);
    Objects.requireNonNull(c.getSkill("Pistolen")).setRating(3);
    Objects.requireNonNull(c.getSkill("Computer")).setRating(2);
    c.setNativeLanguage("Japanisch");
    c.setNuyenBP(10);
    return c;
  }

  /**
   * Hotel und Unterschlupf (RK S. 166–168, ADR-081), noch in der Erschaffung: Hauptlebensstil nach der Hotel-Vorlage
   * „Hotel“ mit Unterhaltung Oberschicht (20 LP, Fahrzeug-Hinweis), dazu ein Unterschlupf ohne SIN wie im Beispiel
   * Pistons (Unterschicht, Fluchttunnel, Unauffällig, Gut zu verteidigen → Verfügbarkeit 12).
   */
  private static Character hotelAndHideout() {
    Character c = new Character("Hotel und Unterschlupf", MetatypeDataLoader.find("Mensch"));
    c.getRuleOptions().setBookEnabled("RC", true);
    Lifestyle hotel = c.getEquipment().getMainLifestyle();
    hotel.setName("Hotel");
    hotel.setAdvanced(true);
    hotel.applyHotel(LifestyleHotel.HOTEL);
    hotel.setGrade(LifestyleCategory.ENTERTAINMENT, LifestyleGrade.HIGH);
    Lifestyle hideout = c.addLifestyle("Unterschlupf");
    hideout.setAdvanced(true);
    for (LifestyleCategory category : LifestyleCategory.values()) {
      hideout.setGrade(category, LifestyleGrade.LOW);
    }
    hideout.setIllegal(true);
    for (String name : List.of("Fluchttunnel", "Unauffällig (Physisch)", "Gut zu verteidigen")) {
      hideout.addQuality(Objects.requireNonNull(LifestyleQualityDataLoader.findByName(name), name));
    }
    c.setNativeLanguage("Englisch");
    c.setNuyenBP(30);
    return c;
  }

  /** Lone-Star-Einheit mitten im Kampf: verletzte und ausgeschaltete Schergen, angeschlagener Anführer, Edge verbraucht. */
  static NpcGroup groupInCombat() {
    NpcGroup group = Objects.requireNonNull(NpcTemplateLoader.findByName("Lone Star Polizeieinheit")).create();
    int boxes = group.getGrunt().getMonitorBoxes();
    NpcCombatant first = group.getMembers().getFirst();
    first.setDamage(3, boxes);
    group.getMembers().get(1).setDamage(boxes, boxes);
    group.getLeaderState().setDamage(2, group.getLeader() == null ? boxes : group.getLeader().getMonitorBoxes());
    group.setEdgeSpent(1);
    return group;
  }
}
