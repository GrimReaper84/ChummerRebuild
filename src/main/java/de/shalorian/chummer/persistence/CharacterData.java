package de.shalorian.chummer.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class CharacterData {

  public @Nullable String name;
  public @Nullable String metatype;
  /** Name aus critters.xml, nur bei Crittern; der Metatyp entsteht dann daraus (ADR-064). */
  public @Nullable String critter;
  public @NonNull List<String> critterPowers = new ArrayList<>();
  public @NonNull List<String> critterWeaknesses = new ArrayList<>();
  /** Sonderfertigkeiten ohne Eintrag in skills.xml (Fliegen). */
  public @NonNull Map<String, Integer> critterSkills = new HashMap<>();
  public boolean created = false;
  /** {@code CreationMethod}-Name; fehlt in Dateien vor ADR-079, dann BP. */
  public @NonNull String creationMethod = "BP";
  /** Startkarma der Karma-Erschaffung (RK S. 44), bei BP 0. */
  public int startKarma = 0;
  /** Ressourcen-Punkte: BP bzw. bei der Karma-Erschaffung in Nuyen getauschtes Karma. */
  public int nuyenBP = 0;
  /** Restschuld aus der Gabe Verschuldet nach dem Abschluss (RK S. 116). */
  public int qualityDebt = 0;
  /** Eingetragener Schaden im Zustandsmonitor (Kästchen); fehlt in Dateien vor 2026-11-12. */
  public int physicalDamage = 0;
  public int stunDamage = 0;
  public @NonNull List<SelectedQualityEntry> selectedQualities = new ArrayList<>();
  public @NonNull Map<String, Integer> attributes = new HashMap<>();
  public int edge = 0;
  /** Verheizte Edgepunkte (GRW S. 99); fehlt in Dateien vor ADR-057. */
  public int edgeBurned = 0;
  /** Ausgegebene Edgepunkte seit dem letzten Auffrischen; fehlt in Dateien vor ADR-057. */
  public int edgeSpent = 0;
  /** Phase von Manisch-depressiv (RK S. 112, {@code ManicPhase}); fehlt in Dateien vor ADR-080 (dann stabil). */
  public @NonNull String manicPhase = "STABLE";
  /**
   * Wert des freigeschalteten Magic- oder Resonance-Attributs, oder null wenn nicht freigeschaltet.
   */
  public @Nullable Integer magic = null;
  public @Nullable Integer resonance = null;
  public @NonNull List<SkillEntry> skills = new ArrayList<>(); // nur Fertigkeiten mit Rating > 0 oder Spezialisierung
  public @NonNull List<KnowledgeSkillEntry> knowledgeSkills = new ArrayList<>();
  public @NonNull List<ContactEntry> contacts = new ArrayList<>();
  public @NonNull List<EnemyEntry> enemies = new ArrayList<>();
  public @NonNull List<String> decoupledGroups = new ArrayList<>();
  public @NonNull List<LogEntryData> karmaLog = new ArrayList<>();
  public @NonNull List<LogEntryData> nuyenLog = new ArrayList<>();
  public @NonNull BiographyData biography = new BiographyData();
  public @NonNull String tradition = "HERMETIC";
  public @NonNull List<String> spellNames = new ArrayList<>();
  public @NonNull List<ComplexFormEntry> complexForms = new ArrayList<>();
  /** Gekaufte Adeptenkräfte; fehlt in Dateien vor 2026-11-12. */
  public @NonNull List<AdeptPowerEntry> adeptPowers = new ArrayList<>();
  /** Magieradept: Magiepunkte für Kräfte. */
  public int adeptMagic = 0;
  /** Initiation bzw. Wandlung; fehlt in Dateien vor ADR-052 (dann Grad 0). */
  public @NonNull InitiationEntry initiation = new InitiationEntry();
  /** Geister und Sprites; fehlt in Dateien vor ADR-053. */
  public @NonNull List<SpiritEntry> spirits = new ArrayList<>();
  /** Im Spielleiter-Modus bei der Erschaffung gratis gelernte Zauber (ADR-070). */
  public @NonNull List<String> gmFreeSpells = new ArrayList<>();
  public @NonNull List<CyberwareEntry> cyberware = new ArrayList<>();
  public @NonNull List<ArmorEntry> armor = new ArrayList<>();
  public @NonNull List<WeaponEntry> weapons = new ArrayList<>();
  public @NonNull List<GearEntry> gear = new ArrayList<>();
  public @NonNull List<VehicleEntry> vehicles = new ArrayList<>();
  /** Lebensstile, der Hauptlebensstil zuerst (ADR-078). */
  public @NonNull List<LifestyleEntry> lifestyles = new ArrayList<>();
  /**
   * Einziger Lebensstil in Dateien vor ADR-078; wird beim Laden zum Hauptlebensstil, wenn {@link #lifestyles} fehlt, und
   * nicht mehr geschrieben.
   */
  @JsonInclude(JsonInclude.Include.NON_NULL)
  public @Nullable LifestyleEntry lifestyle;
  /** Spielleiter-Eingaben zur Reputation; fehlt in Dateien vor ADR-059 (dann alles 0). */
  public @NonNull ReputationData reputation = new ReputationData();
  /** Regel-Einstellungen; fehlt in Dateien vor ADR-061 (dann alles aus). */
  public @NonNull RuleOptionsEntry rules = new RuleOptionsEntry();

  public CharacterData() {
    // Für Jackson-Deserialisierung benötigt (public Felder werden nach dem Konstruktoraufruf per Reflection befüllt).
  }
}