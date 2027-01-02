# Android architecture

## Gradle boundaries

The client is organized around a composition module, shared libraries and feature libraries. The following are observed direct project dependencies. Module build files determine the actual classpath.

| Consumer | Direct project dependencies |
|---|---|
| `:app` | All seven core and six feature modules |
| `:core:data` | common, domain, network, datastore |
| `:core:designsystem` | common, domain |
| `:core:domain` | common, datastore |
| `:core:network` | datastore |
| `:core:common`, `:core:datastore`, `:core:navigation` | No local project dependencies |
| All six features | common, domain, designsystem, navigation |
| Additional for auth, account, home, iot, aichat | data, network |
| Additional for auth and account | datastore |

Unqualified dependencies above are core modules. No feature currently imports a sibling Gradle project. The build graph shows available dependencies, not which classes every screen uses.

## Composition and navigation

Hilt assembles the application graph across modules. NetworkModule provides qualified clients, core data modules bind shared services and repositories, and features contribute local bindings where needed. KSP generates wiring.

The application initializes process-wide work. MainActivity hosts Compose and processes external entry points. AppNavHost selects destinations using serializable routes. MainDashboard coordinates tabs. Follow the callback from the screen to its host before changing back-stack behavior or route arguments.

## Data and presentation

A common read travels from a ViewModel through a use case and repository contract to an implementation, remote data source and Retrofit service. Data transfer objects (DTOs) are mapped to domain models before presentation. Shared device operations illustrate this path. Schedule operations also have feature-local data and domain code.

The common `safeApiCall` helper translates HTTP and transport failures into Resource errors. A successful HTTP status can still contain a failed BaseResponse or missing data. Inspect the repository's success checks and mapper before diagnosing a display failure. UiResource can preserve previous data during refresh. Some screens expose dedicated state classes instead.

Compose observes state from ViewModels. MutableStateFlow commonly backs public StateFlow. Some screens send one-time actions over a Channel. Controllers such as RelayEditor and ApprovalController isolate interactions while using a ViewModel-owned coroutine scope.

## Transport, session and storage

Retrofit uses Gson and OkHttp. The main client attaches session credentials through AuthInterceptor. TokenAuthenticator uses a separate refresh service to avoid recursion. Refresh preserves session identity. A rejected refresh or missing refresh token can end a session. Transport failures alone do not establish expiry.

Preferences DataStore persists credentials, cleanup state, push registration and inbox data. Logout attempts authenticated unregister before clearing credentials. Expiry also triggers local cleanup outside the authenticator. Push delivery and opening an existing notification must respect the current session. Repository memory caches have a different lifetime from persisted preferences.

Server-sent events (SSE) use a dedicated client derived from the main client. Chat events carry message and sequence information. Pending approvals are also fetched over HTTP. Match decisions by approval ID, since an HTTP response and stream event can describe the same action. A missing pending item alone does not prove execution succeeded.

## Verification and limits

Local JVM tests include mapper and state tests, simulated HTTP responses, coroutine tests and Robolectric-backed Compose tests. These establish local behavior, not delivery by Firebase, live streaming compatibility or physical device operation.

The code does not establish a universal use-case-only boundary. Domain currently depends on datastore and common includes Retrofit helpers. Shared and local repositories coexist. No single placement rule for new operations is documented. Check existing ownership and consumers before deciding.
