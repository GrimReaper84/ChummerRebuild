# Library feedback

Proposals for the skill library, written by the `library-feedback` skill. They are applied in the
skill library repository; processed entries are marked there. Do not edit the library from here.

## 2026-12-16 – Generic legacy-analyzer skill

- **Status:** open
- **Target:** new skill `java-workflow:legacy-analyzer` (or its own plugin, e.g. `legacy-migration`); plus
  baseline section A (name it as the optional first step) and template section 11 (subsection "legacy-analyzer")
- **Kind:** new rule
- **Observed:** The Chummer rebuild (JavaFX rebuild of a C# WinForms app) keeps a local skill
  `.claude/skills/csharp-legacy-analyzer/SKILL.md`. Baseline section A, `java-analyzer` and `javafx-planner` already
  expect an optional "legacy step" that fills plan section 4, but the library has no skill that performs it, so every
  project with an old system has to write its own. Only the location of the legacy code and language-specific pitfalls
  (C# improvement system, formula fields in XML data, separate creation/career code paths) are project-specific.
- **Proposal:** a skill with this core (project specifics come from project rules section 11 "legacy-analyzer"):
  > # Legacy analysis
  >
  > You reconstruct what the legacy system **actually does** for one feature and classify it against the source of
  > truth (project rules section 4). Nothing is translated, refactored or planned here.
  >
  > **Read first:** the workflow baseline, then `.claude/project-rules.md`, especially sections 3, 4, 5 and 11
  > ("legacy-analyzer": location of the legacy code and data, entry points, known pitfalls). If the legacy code is not
  > at the given path, ask for it instead of guessing.
  >
  > ## Procedure
  > 1. **Find the entry points:** UI action (handler) → domain methods → data access. Grep for class and field names,
  >    then read the relevant parts; never read very large files completely.
  > 2. **Describe observed behavior**, not assumed intent. If code looks wrong, document what it does and mark it as a
  >    risk instead of silently correcting it.
  > 3. **Capture mode differences** (e.g. creation vs. advancement), because they are frequent and relevant for the
  >    migration.
  > 4. **Measure the data:** how many catalog entries, how many from the core source; this helps the scope cut.
  > 5. **Check every rule against the source:** confirmed (page + paraphrase), contradicted, legacy only (no evidence:
  >    other book or house rule) or unclear. Search translations before concluding "no evidence".
  > 6. **Record the result:** streamlined mode → section 4 "Confirmed rules and legacy behavior" of the plan, then
  >    continue with `java-analyzer`/`javafx-planner` without a stop; otherwise `<feature>_legacy_analysis.md`
  >    (Analyses, section 3), then stop and report. With more than ~1,500 relevant lines, hand the analysis to a fork
  >    agent so the main context stays free.
  >
  > ## Classification (every statement gets one, so the planner knows what to rely on)
  > | Label | Meaning |
  > |---|---|
  > | Confirmed (code + source) | in the code and confirmed by the source |
  > | Confirmed (code) | in the code, source reference missing or not checked |
  > | Probable | plausible, not fully provable |
  > | Unclear | context missing or ambiguous |
  > | Legacy debt | technically questionable (duplication, string comparisons instead of flags); do not copy 1:1 |
  > | Do not adopt without check | possible bug, house rule or workaround |
  >
  > Cite concretely: `File.cs:2076-2198`, `<book> p. 111`.
  >
  > ## Output (own file)
  > Overview (file:lines | role | label) · extracted rules (status, description "if … then …", source, migration
  > relevance, test scenarios) · data models (field | type | meaning | relevant?) · open questions · **hand-over to
  > javafx-planner**: behavior to adopt, rules table, contradictions legacy ↔ source, legacy-only items (propose to
  > defer), legacy debt not to adopt, test scenarios (source examples first), risks. The hand-over must be
  > understandable without the rest of the file.
- **Why generic:** every rebuild of an existing application needs the same separation of observed legacy behavior and
  verified rules; the library skills already reserve the slot (plan section 4, "legacy step") but leave it empty.
- **Bridge rule in this project:** none; the local skill `csharp-legacy-analyzer` stays until the library has the
  skill, then it is replaced by the plugin skill plus project rules section 11.
