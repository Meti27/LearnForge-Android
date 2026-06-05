# Graph Report - .  (2026-06-05)

## Corpus Check
- Corpus is ~10,816 words - fits in a single context window. You may not need a graph.

## Summary
- 170 nodes · 242 edges · 24 communities (16 shown, 8 thin omitted)
- Extraction: 88% EXTRACTED · 12% INFERRED · 0% AMBIGUOUS · INFERRED: 30 edges (avg confidence: 0.82)
- Token cost: 9,800 input · 3,200 output

## Community Hubs (Navigation)
- [[_COMMUNITY_Data Layer & Repository|Data Layer & Repository]]
- [[_COMMUNITY_Supabase Auth & Navigation|Supabase Auth & Navigation]]
- [[_COMMUNITY_Flashcard Review & SRS|Flashcard Review & SRS]]
- [[_COMMUNITY_Home Screen & Session List|Home Screen & Session List]]
- [[_COMMUNITY_Auth Screen & Login Flow|Auth Screen & Login Flow]]
- [[_COMMUNITY_MainActivity & App Theme|MainActivity & App Theme]]
- [[_COMMUNITY_Quiz UI & Option Components|Quiz UI & Option Components]]
- [[_COMMUNITY_Quiz ViewModel & Logic|Quiz ViewModel & Logic]]
- [[_COMMUNITY_Stats Screen & Cards|Stats Screen & Cards]]
- [[_COMMUNITY_Session Detail Screen|Session Detail Screen]]
- [[_COMMUNITY_Stats ViewModel & Computation|Stats ViewModel & Computation]]
- [[_COMMUNITY_UiState & MVVM Architecture|UiState & MVVM Architecture]]
- [[_COMMUNITY_Gradle Build Configuration|Gradle Build Configuration]]
- [[_COMMUNITY_Application Lifecycle|Application Lifecycle]]
- [[_COMMUNITY_Claude Dev Settings|Claude Dev Settings]]
- [[_COMMUNITY_Project Documentation|Project Documentation]]
- [[_COMMUNITY_Background Color Token|Background Color Token]]
- [[_COMMUNITY_Primary Color Token|Primary Color Token]]
- [[_COMMUNITY_Secondary Color Token|Secondary Color Token]]

## God Nodes (most connected - your core abstractions)
1. `LearnForgeNavGraph()` - 26 edges
2. `SessionRepository` - 22 edges
3. `AuthViewModel` - 13 edges
4. `QuizViewModel` - 12 edges
5. `FlashcardReviewViewModel` - 11 edges
6. `HomeViewModel` - 10 edges
7. `StatsViewModel` - 8 edges
8. `HomeScreen()` - 6 edges
9. `QuizScreen()` - 6 edges
10. `FlashcardReviewScreen()` - 6 edges

## Surprising Connections (you probably didn't know these)
- `LearnForgeNavGraph()` --implements--> `Manual DI Pattern (SessionRepository passed via constructors, no Hilt)`  [EXTRACTED]
  app/src/main/java/com/learnforge/android/ui/navigation/LearnForgeNavGraph.kt → CLAUDE.md
- `Repository Query Isolation (all Supabase queries in SessionRepository only)` --rationale_for--> `SessionRepository`  [EXTRACTED]
  CLAUDE.md → app/src/main/java/com/learnforge/android/data/repository/SessionRepository.kt
- `Manual DI Pattern (SessionRepository passed via constructors, no Hilt)` --rationale_for--> `SessionRepository`  [EXTRACTED]
  CLAUDE.md → app/src/main/java/com/learnforge/android/data/repository/SessionRepository.kt
- `LearnForge Android Project` --semantically_similar_to--> `LearnForge CLAUDE.md Project Guidance`  [INFERRED] [semantically similar]
  README.md → CLAUDE.md
- `Splash Auth Gate (hasActiveSession check before routing)` --conceptually_related_to--> `Google OAuth Deep-Link Callback (com.learnforge.android://callback)`  [INFERRED]
  app/src/main/java/com/learnforge/android/ui/navigation/LearnForgeNavGraph.kt → CLAUDE.md

## Hyperedges (group relationships)
- **Google OAuth Flow: MainActivity handles deeplink -> SupabaseProvider processes auth -> NavGraph observes sessionStatus and routes to Home** — mainactivity_mainactivity_handleoauthdeeplink, data_supabaseclient_supabaseprovider, navigation_learnforgenavgraph_learnforgenavgraph, concept_google_oauth_deeplink [EXTRACTED 1.00]
- **Session data layer: SupabaseProvider client -> SessionRepository queries -> Session/sub-models decoded via kotlinx.serialization** — data_supabaseclient_supabaseprovider, repository_sessionrepository_sessionrepository, models_session_session [EXTRACTED 1.00]
- **Manual DI: LearnForgeNavGraph instantiates one SessionRepository and passes it to all ViewModels via factory lambdas** — navigation_learnforgenavgraph_learnforgenavgraph, repository_sessionrepository_sessionrepository, concept_manual_di_pattern [EXTRACTED 1.00]
- **MVVM Screen Trio: ViewModel + Screen + Repository pattern used across all feature screens** — concept_mvvm_pattern, concept_uistate_sealed, home_homeviewmodel_homeviewmodel, home_homescreen_homescreen, quiz_quizviewmodel_quizviewmodel, quiz_quizscreen_quizscreen, review_flashcardreviewviewmodel_flashcardreviewviewmodel, review_flashcardreviewscreen_flashcardreviewscreen, stats_statsviewmodel_statsviewmodel, stats_statsscreen_statsscreen [EXTRACTED 0.95]
- **Design System: Color palette + Typography + Theme applied across all UI components** — theme_color_palette, theme_type_typography, theme_theme_learnforgecolorscheme, theme_theme_learnforgeshapes, theme_theme_learnforgetheme [EXTRACTED 1.00]
- **Study Flow: SessionDetailScreen routes to QuizScreen and FlashcardReviewScreen as primary study modes** — detail_sessiondetailscreen_sessiondetailscreen, quiz_quizscreen_quizscreen, review_flashcardreviewscreen_flashcardreviewscreen [INFERRED 0.95]

## Communities (24 total, 8 thin omitted)

### Community 0 - "Data Layer & Repository"
Cohesion: 0.11
Nodes (13): JSONB Read-Modify-Write (no atomic array-append via REST), Manual DI Pattern (SessionRepository passed via constructors, no Hilt), Repository Query Isolation (all Supabase queries in SessionRepository only), Supabase Row-Level Security (auth.uid() = user_id), CardReview, Flashcard, QuizQuestion, QuizResults (+5 more)

### Community 1 - "Supabase Auth & Navigation"
Cohesion: 0.18
Nodes (13): Google OAuth Deep-Link Callback (com.learnforge.android://callback), Splash Auth Gate (hasActiveSession check before routing), SupabaseProvider, LearnForgeApp (Application subclass), MainActivity.handleOAuthDeeplink(), MainActivity, BottomTab, factory() (+5 more)

### Community 2 - "Flashcard Review & SRS"
Cohesion: 0.19
Nodes (10): FaceContent(), FlashCard(), SRS Rating System (again/hard/good/easy), Centered(), FlashcardReviewScreen(), RatingRow(), ReviewView(), SummaryView() (+2 more)

### Community 3 - "Home Screen & Session List"
Cohesion: 0.17
Nodes (8): CountBadge(), formatTimestamp(), SessionCard(), UiState sealed class (Loading/Success/Error), CenterBox(), EmptyState(), HomeScreen(), HomeViewModel

### Community 4 - "Auth Screen & Login Flow"
Cohesion: 0.19
Nodes (5): AuthField(), AuthScreen(), AuthMode, AuthState, AuthViewModel

### Community 5 - "MainActivity & App Theme"
Cohesion: 0.22
Nodes (6): MainActivity, LearnForge Color Palette, LearnForgeColorScheme (dark only), LearnForgeShapes, LearnForgeTheme(), Typography Scale

### Community 6 - "Quiz UI & Option Components"
Cohesion: 0.29
Nodes (8): QuizOption(), QuizOptionState (enum), QuizOptionState, Centered(), PercentRing(), QuizQuestionView(), QuizScreen(), ScoreScreen()

### Community 8 - "Stats Screen & Cards"
Cohesion: 0.36
Nodes (7): StatCard(), ActivityGrid(), Center(), DomainRow(), SectionCard(), StatsContent(), StatsScreen()

### Community 9 - "Session Detail Screen"
Cohesion: 0.31
Nodes (6): MVVM Pattern (ViewModel + Screen + StateFlow), ActionButton(), Center(), DetailContent(), SessionDetailScreen(), SessionDetailViewModel

### Community 11 - "UiState & MVVM Architecture"
Cohesion: 0.33
Nodes (5): MVVM + StateFlow + UiState architecture pattern, Error, Loading, Success, UiState

### Community 12 - "Gradle Build Configuration"
Cohesion: 0.50
Nodes (4): App Module Build Config (app/build.gradle.kts), BuildConfig Secrets Injection (local.properties -> BuildConfig fields), Root Build Plugins (build.gradle.kts), LearnForge Root Project (settings.gradle.kts)

## Knowledge Gaps
- **19 isolated node(s):** `Loading`, `Success`, `Error`, `BottomTab`, `QuizOptionState` (+14 more)
  These have ≤1 connection - possible missing edges or undocumented components.
- **8 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `LearnForgeNavGraph()` connect `Supabase Auth & Navigation` to `Data Layer & Repository`, `Flashcard Review & SRS`, `Home Screen & Session List`, `Auth Screen & Login Flow`, `MainActivity & App Theme`, `Quiz UI & Option Components`, `Quiz ViewModel & Logic`, `Stats Screen & Cards`, `Session Detail Screen`, `Stats ViewModel & Computation`?**
  _High betweenness centrality (0.589) - this node is a cross-community bridge._
- **Why does `SessionRepository` connect `Data Layer & Repository` to `Supabase Auth & Navigation`?**
  _High betweenness centrality (0.214) - this node is a cross-community bridge._
- **Why does `AuthViewModel` connect `Auth Screen & Login Flow` to `Supabase Auth & Navigation`, `Session Detail Screen`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **Are the 13 inferred relationships involving `LearnForgeNavGraph()` (e.g. with `.onCreate()` and `AuthViewModel`) actually correct?**
  _`LearnForgeNavGraph()` has 13 INFERRED edges - model-reasoned connections that need verification._
- **Are the 2 inferred relationships involving `AuthViewModel` (e.g. with `LearnForgeNavGraph()` and `MVVM Pattern (ViewModel + Screen + StateFlow)`) actually correct?**
  _`AuthViewModel` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Are the 2 inferred relationships involving `QuizViewModel` (e.g. with `LearnForgeNavGraph()` and `MVVM Pattern (ViewModel + Screen + StateFlow)`) actually correct?**
  _`QuizViewModel` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Are the 2 inferred relationships involving `FlashcardReviewViewModel` (e.g. with `LearnForgeNavGraph()` and `MVVM Pattern (ViewModel + Screen + StateFlow)`) actually correct?**
  _`FlashcardReviewViewModel` has 2 INFERRED edges - model-reasoned connections that need verification._