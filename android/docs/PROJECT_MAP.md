# Android project map

Paths start at the Android Gradle root. For Kotlin files below, use the named module and unique filename with `rg --files feature/iot -g IotRelayItem.kt` or the equivalent scoped search.

## Module index

| Directory | Ownership |
|---|---|
| `app/` | Startup, navigation host, dashboard, system integration |
| `core/common/` | Results, errors, dispatchers, HTTP helpers |
| `core/domain/` | Shared models, repository contracts, use cases |
| `core/data/` | Shared API services, mappers, repositories, bindings |
| `core/network/` | HTTP clients, authentication, streaming factory |
| `core/datastore/` | Session, inbox and push preferences |
| `core/designsystem/` | Compose theme, icons, controls, dialogs and sheets |
| `core/navigation/` | Typed routes and navigation result keys |
| `feature/auth/`, `feature/account/` | Sign-in, registration, OTP, recovery and profile management |
| `feature/home/`, `feature/iot/` | Device entry points, device details, controls and schedules |
| `feature/aichat/`, `feature/notification/` | AI conversations and approvals, notification inbox |

## Task lookup

| Task | Start here | Follow if needed |
|---|---|---|
| Launch or navigate | app — SerakarsaApp.kt, MainActivity.kt | AppNavHost.kt, MainDashboard.kt, core/navigation — Routes.kt |
| Add a feature or dependency | `settings.gradle.kts`, `gradle/libs.versions.toml` | Module build.gradle.kts, `app/build.gradle.kts` |
| Trace injection | app — CoreModule.kt | core/data — ApiModule.kt, RepositoryModule.kt |
| Integrate HTTP | core/network — NetworkModule.kt | core/common — SaveApiCall.kt, core/data — GlobalIotApiService.kt |
| Session or storage | core/network — TokenAuthenticator.kt | core/datastore — AuthPreferencesImpl.kt, core/data — SessionCleanupManager.kt |
| Shared UI | core/designsystem — Theme.kt, SerakarsaCard.kt | NavigableBottomSheet.kt |
| Device controls | feature/iot — IotDeviceDetailViewModel.kt | RelayEditor.kt, core/data — GlobalIotRepositoryImpl.kt |
| Chat | feature/aichat — AiChatStreamingApiImpl.kt | ApprovalController.kt |
| Push delivery | app — MyFirebaseMessagingService.kt | core/data — PushDeliveryGuard.kt |
| Build failure | `README.md`, `build.gradle.kts` | `gradle/wrapper/gradle-wrapper.properties`, failing module's build file |

## Tests and exclusions

Look under the affected module's `src/test/java/`. Examples include RelayApiTest.kt, AiChatContractTest.kt and SheetNavigationTest.kt. Search source and resources under `src/main/`. Skip module build outputs, generated Hilt/KSP sources, .gradle, .kotlin and IDE caches during routine work.
