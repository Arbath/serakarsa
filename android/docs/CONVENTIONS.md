# Android implementation conventions

These are recurring patterns. Match nearby code where implementations vary.

## Source organization

- Production Kotlin usually lives under `src/main/java/com/teknohole/serakarsa/` inside the module. Library packages typically add `core.<module>` or `feature.<module>`. Check the package declaration and module namespace.
- Files often match the principal type or composable. Closely related state types may share a file. Feature folders commonly use presentation, domain and data where those responsibilities exist.
- Classes, composables and objects use PascalCase. Functions, callbacks and properties use lower camel case. Event handlers often start with `on`. Contracts generally use descriptive names without an I prefix. Examples include AiChatRepository and AiChatRepositoryImpl.
- Keep implementation helpers private or internal where appropriate. Both wildcard and explicit imports occur. Comments include Indonesian and English. There is no observed project-wide import or comment-language policy.

## Compose, state and navigation

- HomeViewModel and NotificationViewModel illustrate private mutable state, read-only exposure and separate events. AiChatViewModel combines flows. Use the existing screen's approach to loading, refresh and errors.
- Observe state near the screen boundary. Pass values, callbacks and a Modifier to child composables. IotRelayControl and IotRelayItem illustrate separate open and toggle actions. Check MaterialTheme and shared controls for existing styles.
- Routes.kt uses serializable objects for simple destinations and classes for arguments. Check the corresponding destination registration and SavedStateHandle decoding when changing arguments.

## Services and concurrency

- Hilt commonly uses constructor injection, `@Binds` for interfaces and `@Provides` for constructed dependencies. Feature bindings may live under di or data/di. Check the relevant qualifier before selecting an HTTP client or dispatcher.
- Use suspend functions for individual requests and Flow for streams. ViewModels commonly launch work in viewModelScope. Preserve cancellation in exception handlers. AiChatStreamingApiImpl illustrates callbackFlow and connection cleanup.
- Retrofit services declare paths and request bodies. Gson DTOs use SerializedName for wire keys. Mapper extensions often use `toDomain()`. Check nullability, response flags and status conversions in IotRelayMapper.kt and GlobalIotRepositoryImpl.kt.
- Keep backend errors distinct from UI text. Check existing Resource handling and `asUiText()` calls before adding error messages.

## Tests and tooling

- Mirror module packages in local tests. AiChatViewModelTest uses a fake repository and coroutine test dispatcher. AiChatContractTest simulates HTTP responses. SheetNavigationTest uses a Compose rule under Robolectric.
- Follow the surrounding Kotlin indentation, line wrapping and Gradle catalog aliases. Android Lint is available through the Android Gradle plugin. No dedicated Kotlin formatter or repository-wide ktlint, Detekt or Spotless configuration was identified.
