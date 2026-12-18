# C4 Ministries — Mission & Platform (The Bridge)

> **Primary Identity:** **C4 Ministries** (Katie & Dustin) — *Equipping our church family to walk daily with Christ, care for the homebound, and remember God's faithfulness together.*
> **Integrated Engine:** **The Bridge** (`C:\Users\ricky\code\the-bridge` / `https://github.com/rickyaguay-ui/the-bridge.git`)
> **Platform:** Native Android (Kotlin, Jetpack Compose, Room + SQLCipher, Media3 ExoPlayer)
> **Phase 1 Focus:** **C4 Ministries Platform** — core personal Bridge experience (Follower, Abide, Caregiver, My Walk & Stones of Remembrance, personal Sticky Notes, and C4 artwork/narration).
> **Phase 2 (Deferred):** Congregation-wide features (shared community corkboard batching, Shepherd OAuth mode, and Congregation Pulse dashboard).

---

## 1. Repository & Tooling Diagnostic

### 1.1 Gradle & Stack (`settings.gradle.kts`, `app/build.gradle.kts`)
- **Modules:** Single `:app` module (`com.thebridge.app`)
- **SDK:** `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`, Java 17
- **UI:** Jetpack Compose (`compose-bom:2024.06.00`), Material 3, Navigation Compose `2.9.8`
- **Persistence:** Room `2.6.1` (KSP) + SQLCipher `4.5.4` + `security-crypto` (`DatabasePassphraseProvider`)
- **Media:** Media3 ExoPlayer `1.4.1`
- **Testing:** JUnit `4.13.2` (6 existing unit test files under `app/src/test/java/com/thebridge/app/`)

### 1.2 Existing Data Layer & Event Sourcing (`BridgeDatabase.kt` v3, `Entities.kt`, `Models.kt`)
- **Modes (`UserMode`):** `FOLLOWER`, `CAREGIVER`, `ABIDE` (Shepherd Mode is intentionally omitted from `UserMode` and `ModeSelector.kt` today).
- **Append-Only Event Log (`user_event_log` / `UserEventEntity`):**
  - `EventSource` (`WORD`, `CONVERSATION`, `SYSTEM`), `eventType`, `payload`, `createdAtEpochMillis`.
  - `EventLogDao` has `@Insert` and `@Query("SELECT * FROM user_event_log ORDER BY createdAtEpochMillis DESC")` — **no update/delete methods**, preserving append-only history.
- **Stones of Remembrance (`stones_of_remembrance` / `StoneOfRemembranceEntity`):**
  - Currently stores `whatIAsked`, `whatGodDid`, `rememberedOnLabel`, `createdAtEpochMillis`.
  - `StonesOfRemembranceScreen.kt` renders a card list rather than a stained-glass mosaic tile grid or "My Walk" path.
- **Sticky Notes (`sticky_notes` / `StickyNoteEntity`):**
  - Currently stores `noteText`, `categoryTag`, `archived`, `createdAtEpochMillis`, `updatedAtEpochMillis`.
  - `StickyNotesScreen.kt` has `LocalFireDepartment` icon and `StickyNoteExporter` (`ACTION_SEND`), without topic batching (`grief`, `healing`, `peace`, `provision`) or frankincense smoke-rise animation.

### 1.3 Existing Media & `prezapp.com` Check
- **Drawables (`app/src/main/res/drawable/`):** 8 biblical avatars (`avatar_david`, `avatar_mary`, `avatar_mary_magdalene`, `avatar_moses`, `avatar_paul`, `avatar_peter`, `avatar_rahab`, `avatar_ruth`), 6 Armor of God assets, `porch_door_scene.jpg`, `sanctuary_full_armor.jpg`.
- **Raw Media (`app/src/main/res/raw/`):** `covenant_intro.mp4`, `porch_welcome.mp3`, `wind_down_prayer.mp3`.
- **`prezapp.com` References:** **0** references found in `the-bridge`.

---

## 2. Phase 1: C4 Ministries Platform (Core Build)

### 2.1 Database Migration (`MIGRATION_3_4` — Preserves `user_event_log`)
Keep `user_event_log` strictly append-only. Add Phase 1 tables via `MIGRATION_3_4` (bump `@Database(version = 4)`):

1. **`walk_milestones` (`WalkMilestoneEntity`)** — Derived/projected from `user_event_log` or recorded alongside it:
   - `id: Long`, `mosaicPackId: String`, `stoneId: String`, `status: WalkStatus` (`STRONGHOLD_VICTORY`, `IN_PROGRESS`, `CARRIED_PRAYER`), `reflectionNote: String`, `unlockedAtEpochMillis: Long`.
2. **`caregiver_sanctuary_config` (`CaregiverSanctuaryEntity`)**:
   - `id: Long = 1`, `localChurchName: String`, `youtubeChannelUrl: String`, `customSanctuaryImageUri: String?`, `customScreenImageUri: String?`, `highContrastEnabled: Boolean`, `updatedAtEpochMillis: Long`.

*(Deferred to Phase 2: `sticky_note_batches` and `shepherd_session_state` for congregation-wide corkboard batching and Shepherd OAuth.)*

### 2.2 Modes & Screens to Create / Extend

#### A. Follower & Abide — "My Walk" & Stones of Remembrance Mosaic
- **Screen:** `MyWalkMosaicScreen.kt` (extends `StonesOfRemembranceScreen.kt`)
- **Behavior:**
  - Renders a vertical "My Walk" path with checkmarks for stronghold victories, gentle "still in progress" markers, and revisited past prayers.
  - Displays the C4 Ministries stained-glass mosaic (`base_tile_grid.png` dimmed underneath, lighting up individual `stone_XX_*.png` layers as stones are laid, transitioning to `completed_mosaic.png` when a pack finishes).
  - Plays paired ElevenLabs `.mp3` reflections via Media3 `ExoPlayer` from `assets/narration/remembrance/...`.

#### B. Caregiver Mode — Accessible Home Sanctuary
- **Screen:** `CaregiverSanctuaryScreen.kt`
- **Behavior:**
  - Lets caregivers/homebound users pick a local photo (`ActivityResultContracts.PickVisualMedia`) copied into app-private storage (`filesDir/caregiver_sanctuary.jpg`) so no third-party copyrighted church imagery is bundled.
  - Falls back to `assets/caregiver/c4_sanctuary_backdrop_fallback.png` when no custom photo is set.
  - Provides high-contrast, large-tap-target controls and a direct `Intent.ACTION_VIEW` deep link to the user's local church YouTube channel/livestream.

#### C. Hidden Verified Shepherd OAuth Mode
- **Entry Point:** **Completely hidden** from `ModeSelector.kt`. Unlocked only via a dedicated gesture/settings entry + OAuth + church shepherd verification (`ShepherdAuthGateScreen.kt`).
- **Screens:**
  - `ShepherdPulseDashboardScreen.kt`: Shows only aggregated, non-identifying counts (active weekly users, batched topic counts for `grief`, `healing`, `peace`, `provision`).
  - `ShepherdStudyBoardScreen.kt`: Pastor/doctrine sermon-prep organizer (assists the pastor's own notes/outline; never auto-generates or replaces the pastor's voice), **Logos Bible Software** integration (`logosres:` / `ref.ly` deep links + sermon-prep markdown/text import-export), prayer-dispatch prompts, announcements, and volunteer/planning board.

#### D. Sticky Notes Ministries & Frankincense Rise
- **Screen:** Extend `StickyNotesScreen.kt`
- **Behavior:**
  - Color-coded topic chips matching `topicPalette` in `assets_spec/c4_bridge_manifest.json` (`grief` `#5B6C8F`, `healing` `#2E7D6B`, `peace` `#7A6A9B`, `provision` `#C48A2C`).
  - Submitting a prayer triggers a Compose `Canvas` + `fx_frankincense_wisp.png` rising smoke animation over `fx_incense_burner.png`.

### 2.3 C4 Ministries Integration Layer (Katie & Dustin)
- **Official C4 Brand Palette (from Katie's Artwork):** Deep Navy `#0A1633`, C4 Blue `#0077C8`, Teal `#00A896`, Gold `#FDB813`, Crimson `#D92B2B` (reference files saved in `docs/c4_brand_refs/`).
- **Decoupled Church Config (`ChurchMinistryProfile`):** Keeps Ricky's core Bridge experience intact while letting C4 Ministries (Katie & Dustin) plug in their church name, YouTube channel/livestream links, C4 stained-glass & era artwork (`assets_spec/c4_bridge_manifest.json`), announcements, volunteer/planning board items, and verified Shepherd OAuth access.
- **Katie's Studio & Congregation Keepsakes:** Supports generating/exporting church event flyers (matching/upgrading C4's *Christmas Dinner* and *Outpouring 2027* style), **Memory Tins** (photo collages from church events), and **Collectible Faith Figures** (like Dustin's figure) from congregation photo shoots.
- **Zero-Lock-In Design:** Any church-specific copy, schedule, or media pack can be updated or swapped without touching `user_event_log` or the core Follower/Abide/Caregiver flows.

---

## 3. Privacy & Anonymization Rules (Mandatory)

1. **No Raw Text in Shepherd Dashboard:** `ShepherdPulseDashboardScreen` must **never** query `sticky_notes.noteText`, `conversation_entry.message`, or `stones_of_remembrance` text. It may only read aggregated bucket counts (`COUNT(*)` grouped by `StickyTopic`).
2. **Minimum Threshold (k-Anonymity):** Topic buckets with fewer than `3` notes display `"A few in the congregation"` instead of an exact small count to prevent indirect identification.
3. **Local-First Caregiver Media:** User-uploaded church/TV/pastor photos stay strictly on-device in `context.filesDir` and are never uploaded or synced.
4. **Append-Only Integrity:** `user_event_log` remains insert-only; mode switches and milestone completions append new `UserEventEntity` rows without mutating history.

---

## 4. C4 Ministries Artwork & ElevenLabs Audio Generation

All asset definitions live in `assets_spec/c4_bridge_manifest.json` and are built by `scripts/build_bridge_media.mjs` (zero per-call LLM billing).

### Step 1: Set Environment Variables (`.env` in `C:\Users\ricky\code\the-bridge`)
```env
CLOUDFLARE_ACCOUNT_ID=your_cloudflare_account_id
CLOUDFLARE_API_TOKEN=your_cloudflare_api_token
ELEVENLABS_API_KEY=your_elevenlabs_api_key
ELEVENLABS_VOICE_ID=21m00Tcm4TlvDq8ikWAM
```

### Step 2: Dry-Run the Manifest
```powershell
cd C:\Users\ricky\code\the-bridge
node scripts/build_bridge_media.mjs --dry-run
```

### Step 3: Generate C4 Ministries Artwork (Cloudflare FLUX)
```powershell
node --env-file=.env scripts/build_bridge_media.mjs --images-only
```

### Step 4: Generate Paired Narration Clips (ElevenLabs)
```powershell
node --env-file=.env scripts/build_bridge_media.mjs --audio-only
```

### Step 5: Generate Both Together (or Filter by Category)
```powershell
node --env-file=.env scripts/build_bridge_media.mjs
# Optional category filter:
node --env-file=.env scripts/build_bridge_media.mjs --category=disciplesVariedAvatars
```

---

## 5. Megachurch Benchmarks Tailored for C4 Ministries (~50-Person Church)

We can build Phases 1–3 independently right now using configurable defaults (`ChurchMinistryProfile`) without waiting on Katie and Dustin, by taking what works from top megachurch apps (Life.Church, Lakewood, Subsplash, Planning Center, Pushpay) and right-sizing it for a close-knit ~50-person congregation:

| Feature Area | Megachurch Pattern (Life.Church / Lakewood / Subsplash / Planning Center) | Right-Sized for C4 Ministries (~50 People) |
| :--- | :--- | :--- |
| **Livestream & Sermons** | Multi-campus CDN, heavy video hosting, paid streaming tiers | Zero-cost YouTube channel/livestream deep link + Caregiver local photo sanctuary (`c4_sanctuary_backdrop_fallback.png`) |
| **Daily Walk & Discipleship** | Generic reading plans and streak badges | **The Bridge** `Follower` & `Abide` modes, `My Walk` checkmarks, and stained-glass `Stones of Remembrance` mosaic |
| **Prayer Wall & Pastoral Pulse** | Public prayer feeds or staff CRM tickets | **Sticky Notes Ministries** + **Frankincense Rise**; k-anonymity batching (`grief`, `healing`, `peace`, `provision`) so nobody in a 50-person church is accidentally outed |
| **Announcements & Volunteers** | Multi-department scheduling matrices & per-seat SaaS fees | Lightweight **Volunteer/Planning Board**, **Announcements**, and **Prayer Dispatch** inside hidden verified **Shepherd OAuth Mode** |
| **Giving & Custom Branding** | Proprietary payment gateways + $150–$500/mo platform fees | External link to C4's existing giving URL + `ChurchMinistryProfile` config so C4 owns its data and pays $0/mo platform SaaS |

### Autonomous Phase 1–3 Execution (No Blockers from C4)
- **Phase 1:** Core Bridge (`Follower`, `Abide`, `Caregiver`, `My Walk` mosaic, personal `Sticky Notes` + Frankincense Rise, `MIGRATION_3_4`, C4 FLUX/ElevenLabs media).
- **Phase 2:** Congregation Corkboard batching + k-anonymity aggregation + `ChurchMinistryProfile` loader.
- **Phase 3:** Hidden verified **Shepherd OAuth Mode** (Congregation Pulse, Sermon/Doctrine Study Organizer, Announcements, Volunteer/Planning Board).

---

## 6. 2026 Pastoral Bible Study Stack & Local Ollama Runtime

Shepherd OAuth Mode pairs trusted, theology-grounded 2026 pastoral platforms with **local Ollama** execution so C4 Ministries gets zero-hallucination study workflows at **$0 per-call cloud AI cost**:

| Platform | Role in Pastor Workflow | Bridge / Shepherd Integration |
| :--- | :--- | :--- |
| **Logos Bible Software (Logos AI)** | Library-backed exegesis, commentaries, lexicons, Smart Search citations, Sermon Assistant | `logosres:` / `ref.ly` deep links + markdown/text export import into `ShepherdStudyBoardScreen` |
| **Sermonary (Sermary)** | Preaching outline & manuscript structuring + weekday discussion guides | Import sermon outline/manuscript into **The Bridge** weekday `Follower` / `Abide` cards |
| **Pulpit AI (Subsplash)** | Post-sermon repurposing into small-group guides, devotionals, and newsletters | Optional sermon audio/transcript handoff & small-group guide sync |
| **Gloo Content Studio** | Values-aligned church team workspace for youth/kids/communications | Optional team comms & announcement export |
| **Local Ollama (`127.0.0.1:11434`)** | Local-first AI runtime (`0%` cloud quota, `$0` per-call API billing) | Runs on church/control-room host to summarize Dustin & Katie's *own* imported Logos/sermon notes into weekday Bridge cards, classify anonymous Sticky Notes themes, and power local reflection drafts without sending private church data to paid cloud LLMs |

---

## 7. Autonomous Elicitation & Onboarding Pipeline (C4 Validation Loop)

C4 Ministries serves as the first live validation baseline for a repeatable, autonomous client onboarding pipeline powered by local Ollama:

1. **Structured Interview Prompt (`elicitation_prompt`):** A domain-specific interview script runs locally on Ollama to ask pastors/stakeholders targeted questions (mission statement, YouTube/livestream URL, Logos/sermon workflow, caregiver needs, volunteer/announcement structure) without requiring a multi-week on-site consultation.
2. **Canonical Package Output:** The interview outputs an editable `ChurchMinistryProfile` + `build-spec.json` bundle (with human-in-the-loop editability if a stakeholder gets stuck).
3. **Validate -> Break -> Fix -> Re-validate Loop:** Run the pipeline with C4 Ministries (Katie & Dustin), log every edge case or friction point where the interview or generated spec breaks, refine the prompt/schema, and re-validate before scaling to other domains.

---

## 8. Deep Synthesis: Melding `the-bridge` + C4 Ministries + 2026 App Benchmarks

### What `the-bridge` Already Is (`docs/VISION_SPEC.md`)
- **Core Differentiator:** Depth of relationship over time via deterministic **WordForge** (event-sourced stronghold/growth tracking, never generative AI) + SQLCipher-encrypted local Room DB + **Ask Further** share-sheet handoff.
- **Built Foundation (Layers 1–4):** `CovenantIntro`, `ModeSelector` (`Follower`, `Caregiver`, `Abide`), `HomePorchIntro`, `AvatarSelection` (8 biblical portraits), `Sanctuary` (Armor of God), `FollowerPlanCatalog`, `PsalmProverbLibrary`, `StonesOfRemembranceScreen`, and `StickyNotesScreen`.

### What C4 Ministries Is (`c4ministries.net`)
- **Identity:** Mustang, OK Pentecostal church (~50 members) led by **Pastor Dustin Peyton** and **First Lady Katie Peyton** (`@C4Ministries-iw8km`), centered on the **4 C's: Community, Congregation, Communion, and Christ**.

### Melded Architecture (Hallow / Glorify / YouVersion / Gloo Quality Bar)
| C4 Pillar | 2026 Benchmark Inspiration | Melded `the-bridge` + C4 Feature |
| :--- | :--- | :--- |
| **Christ** | YouVersion reading plans + WordForge | `Follower` & `Abide` daily walk, `PsalmProverbLibrary`, `Sanctuary` (Armor of God) |
| **Communion** | Hallow (Lectio Divina / Examen) + Glorify (worship audio) | Offline ElevenLabs narration + `My Walk` stained-glass `Stones of Remembrance` mosaic |
| **Community** | Hallow Prayer Families + accessible remote worship | `Caregiver` home sanctuary (local church photo + `@C4Ministries-iw8km` YouTube link) + `Sticky Notes` Frankincense Rise |
| **Congregation** | Gloo / Subsplash / Logos pastoral stack | Hidden verified `Shepherd` OAuth mode (k-anonymity Congregation Pulse, Logos/Ollama sermon-to-weekday cards, Announcements, Volunteer Board) |
