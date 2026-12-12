# Documentação Técnica Completa — Ricard Tech — Telemetria e Análise (Android Nativo)

## 1. Visão Geral, Propósito e Métricas do Projeto
O **Ricard Tech — Telemetria e Análise** (`com.ricardtech.telemetry`) é o aplicativo Android nativo oficial para observabilidade, telemetria, análise de tráfego, monitoramento de disponibilidade, acompanhamento de erros e administração de aplicações conectadas ao servidor **Aptabase** (`https://telemetry.ricardtech.top`).

- **Versão Atual:** `1.3.1` (`versionCode = 10301`)
- **Identificador do Pacote (`applicationId`):** `com.ricardtech.telemetry`
- **SDK Android:** `minSdk 24` · `targetSdk 34` · `compileSdk 34` · JVM `17`
- **Stack Tecnológica:** Kotlin `2.0.0` · Jetpack Compose BOM `2024.09.03` · Material 3 · Navigation Compose `2.7.7` · Lifecycle/ViewModel `2.8.2` · Coroutines `1.8.1` · Retrofit `2.11.0` · OkHttp `4.12.0` · Gson `2.11.0` · DataStore Preferences `1.1.1`
- **Métricas Atuais de Código-Fonte:** **5.961 linhas** de código em **29 arquivos-fonte** (`19` `.kt` com **5.745 linhas** · `3` `.kts` com **133 linhas** · `7` `.xml` com **83 linhas**).

---

## 2. Identidade Visual, Idioma e Design System
- **Idioma 100% Português do Brasil (`pt-BR`):** Todos os menus, títulos, abas, botões, campos de formulário, rótulos de gráficos, mensagens de erro e diálogos utilizam exclusivamente Português do Brasil.
- **Nome Oficial (`app/src/main/res/values/strings.xml`):** `Ricard Tech — Telemetria e Análise`.
- **Ícone e Logo (`ic_launcher_background.xml`, `ic_launcher_foreground.xml`, `RicardBrandLogoBadge`, `logo_ricard_telemetry.png`):**
  - Reproduz fielmente a marca do painel web (`BrandLogo.vue`): quadrado arredondado com gradiente linear azul (`#2563EB` → `#60A5FA`), traço de pulso branco (`M10 26h6l4-11 5 16 4-9 3 4h6`) e ponto indicador branco no canto superior direito.
  - Exportado também como arquivo raster local `logo_ricard_telemetry.png` (`512×512`, `26 KB`) para publicação na Loja de Aplicativos (`loja.ricardtv.top`).
- **Paleta de Cores (`ui/theme/Theme.kt` — Tema Azul Appwrite):**
  - **Modo Escuro (padrão):** Fundo `BgDark` (`#07090F`), Superfície `SurfaceDark` (`#0E121B`), Card `CardDark` (`#141925`), Borda `BorderDark` (`#1E2430`), Primário `PrimaryBlue` (`#3B82F6`), Secundário `PrimaryBlueLight` (`#60A5FA`), Sucesso `SuccessGreen` (`#2EB872`), Alerta `WarningAmber` (`#F59E0B`), Erro `DangerRed` (`#DC2626`).
  - **Modo Claro:** Fundo `#FCFCFD`, Superfície/Card `#FFFFFF`, Card variante `#F3F4F8`, Borda `#E2E6EE`, Primário `PrimaryBlueDeep` (`#2563EB`), Erro `#E53E3E`.

---

## 3. Arquitetura Completa por Pacotes, Classes e Métodos

### 3.1 Modelos de Dados (`data/model/TelemetryModels.kt`)
Define todos os DTOs serializados via Gson em paridade com o backend Rust do Aptabase:
- **Autenticação & Versão:** `LoginRequest(email, password)`, `UserAccount(id, name, email)`, `VersionResponse(version)`.
- **Aplicações & Equipe:** `AppItem(id, name, iconPath, appKey, category, hasOwnership, hasEvents, lockReason)`, `CreateAppRequest`, `UpdateAppRequest`, `AppShareDto(email, createdAt)`.
- **Métricas & Séries Temporais:** `KeyMetricsResponse(current, previous)`, `KeyMetricsBucket(dailyUsers, sessions, events, durationSeconds)`, `PeriodicPoint(period, sessions, events)`, `BandwidthPoint(bucketHour, inboundBytes, outboundBytes, requestsCount)`, `AppUsageSummary(id, name, category, events, sessions, dailyUsers, liveCount, bandwidthBytes)`.
- **Rankings & Engajamento:** `TopNItem(name, value)` (alinhado ao retorno real `/api/_stats/top-*`), `DeviceDetailedItem(name, devices, sessions, events)` (alinhado a `/api/_stats/top-devices-detailed`), `EngagementStats(avgSessionDuration, avgEventsPerSession, viewsPerVisit, bounceRate)`, `PropItem(stringKey, stringValue, events)`.
- **Sessões & Atividade:** `SessionItem(id, startedAt, duration, eventsCount, appVersion, countryCode, regionName, osName, osVersion, deviceModel, clientIp, dnsHost, userName)`, `PaginatedActivities(items, total, page, pageSize, totalPages)`, `SessionDetails(..., eventsName, eventsTimestamp, eventsStringProps)`.
- **Erros:** `ErrorItem(errorId, timestamp, errorType, errorMessage, stackTrace, platform, osName, osVersion, appVersion, sdkVersion, sessionId, severity, kind)`.
- **Monitores, Bancos e Alertas:** `MonitorItem(id, name, kind, target, threshold, intervalSeconds, enabled, lastStatus, lastCheckedAt, lastError)`, `CreateMonitorRequest`, `MonitorHistoryItem(id, checkedAt, status, detail)`, `DbHealthItem(name, engine, endpoint, status, latencyMs)`, `AlertRule`, `AppAlertsConfig`.
- **Exportação S3/RustFS:** `S3ExportConfig(s3Endpoint, s3Bucket, s3Region, s3AccessKey, s3SecretKey, enabled, lastExportedAt)`.

### 3.2 Camada de Rede, Cookies e Preferências (`data/api/` e `data/prefs/`)
- **`AptabaseApi.kt`**:
  - Autenticação: `getVersion()`, `login()`, `getMe()`, `signout()`.
  - Apps & Equipe: `listApps()`, `createApp()`, `updateApp()`, `deleteApp()`, `listShares()`, `addShare()`, `removeShare()`.
  - Estatísticas: `getMetrics()`, `getPeriodic()`, `getBandwidth()`, `getLiveSessions()`, `getActivitySessions()`, `getHistoricalSessions()`, `getSessionDetails()`, `getTopCountries()`, `getTopOs()`, `getTopAppVersions()`, `getTopEvents()`, `getTopDevicesDetailed()`, `getEngagement()`, `getTrafficSources()`, `getTopProps()`.
  - Erros, Exportação, Monitores e Alertas: `getAppErrors()`, `getAppErrorById()`, `getAlerts()`, `testTelegramAlert()`, `testWhatsgoAlert()`, `getS3Export()`, `saveS3Export()`, `syncS3Export()`, `listMonitors()`, `createMonitor()`, `deleteMonitor()`, `getMonitorHistory()`, `getDatabasesHealth()`.
- **`RetrofitClient.kt`**: Instância OkHttp com `SessionCookieJar`, timeouts explícitos (`15s` connect, `25s` read, `15s` write) e recriação thread-safe quando o usuário altera `baseUrl`.
- **`SessionCookieJar.kt`**: Armazena cookies `HttpOnly` em `SharedPreferences` (`aptabase_cookies`) por host, mantendo a sessão autenticada entre reinicializações.
- **`PrefsManager.kt`**: Persistência reativa via Jetpack DataStore (`base_url` padrão `https://telemetry.ricardtech.top/`, `selected_app_id`, `dark_mode`).

### 3.3 Atualização Automática OTA via Loja de Aplicativos (`data/updater/`)
- **`AppUpdateChecker.kt`**:
  - Consulta `GET https://loja.ricardtv.top/app/version?package=com.ricardtech.telemetry` (timeout `10s`).
  - Compara `versionCode` remoto vs local (`PackageInfo.longVersionCode`) e, em fallback, compara `versionName` semanticamente (`isNewer`).
- **`UpdateDialog.kt` (`UpdateAvailableDialog`)**:
  - Exibido automaticamente na inicialização do `MainActivity` (`LaunchedEffect(Unit) { vm.checkForUpdates(manual = false) }`) sempre que houver versão mais nova na Loja, ou sob demanda em **Configurações → Verificar Atualizações (Loja Oficial)**.
  - Exibe versão instalada, nova versão, descrição da atualização e botão **Baixar atualização**, que abre diretamente o link `downloadUrl.ifBlank { updateUrl }` (ex.: `https://loja.ricardtv.top/go/telemetry`) no navegador/instalador para download direto do novo APK.

### 3.4 Gerenciamento de Estado (`viewmodel/TelemetryViewModel.kt`)
- **`TelemetryUiState`**: Estado imutável consolidando sessão, lista de aplicativos, `selectedAppId` (`""` = Todos os Aplicativos), período (`H24`, `D7`, `D30`, `ALL`), métricas globais/por app (`usageDurationSeconds`, `bandwidthRows`), séries temporais, atividade paginada, linha do tempo, erros, fontes de tráfego, propriedades, monitores, saúde dos bancos, histórico de monitor, compartilhamentos, S3/RustFS e `availableUpdate`.
- **Execução Concorrente:** `loadOverviewInternal()` e `loadAnalyticsInternal()` usam `coroutineScope` + `async`/`awaitAll` para carregar todos os endpoints em paralelo sem travar a UI.
- **Ações de Mutação:** `createApp`, `renameApp`, `deleteApp`, `addShare`, `removeShare`, `saveS3Export`, `syncS3Export`, `createMonitor`, `deleteMonitor`, `loadMonitorHistory`, `testTelegramAlert`, `testWhatsgoAlert`, `checkForUpdates`.

### 3.5 Telas e Navegação Jetpack Compose (`MainActivity.kt` e `ui/`)
- **`MainActivity.kt` (`TelemetryMainShell`)**:
  - **`TopAppBar` fixa**: Seletor global de aplicativo sempre acessível no topo (`Todos os Aplicativos` ou aplicativo selecionado) + indicador de atualização/botão Atualizar.
  - **Regra anti-salto silencioso**: Ao abrir seções específicas de aplicativo (`Painel`, `Ao Vivo`, `Usuários & Sessões`, `Funis`, `Exportar`, `Instruções`, `Configurações`) estando em `Todos os Aplicativos`, o app abre o `AppSelectorBottomSheet` pedindo para escolher explicitamente o aplicativo em vez de redirecionar silenciosamente para o primeiro app da lista.
  - **`NavigationBar` inferior (4 abas):**
    1. **`Início` (`OverviewScreen.kt`)**: Filtros `24h` / `7d` / `30d`, 4 cards de KPI (`Banda Total (API)`, `Eventos`, `Usuários Diários`, `Sessões` + `ao vivo agora`), gráfico nativo `Canvas` (`ActivityLineChart` com alternância Eventos/Sessões), cards clicáveis de **Consumo por aplicativo** e card de **Principais Países**.
    2. **`Atividade` (`ActivityScreen.kt`)**: Cards responsivos (sem tabelas horizontais) com iniciais, usuário/ID, bandeira + região, dispositivo + SO, badge da versão do app, IP, total de eventos, duração e data/hora formatada (`dd/MM/yyyy HH:mm:ss`) + paginação; tocar abre `SessionTimelineBottomSheet`.
    3. **`Erros` (`ErrorsScreen.kt`)**: Filtros por severidade (`Todos`, `Fatal / Crítico`, `Erro`, `Aviso`) e cards clicáveis que abrem `ErrorDetailBottomSheet` com **Mensagem Completa** (botão Copiar), **Rastreamento de Pilha** (scroll horizontal + Copiar), biblioteca, SO/versão e botão **Ver Sessão na Linha do Tempo**.
    4. **`Mais` (`MoreAndSubScreens.kt` + `InstructionsContent.kt`)**: Grade em cards agrupados com 100% das seções do console web:
       - **Observabilidade:** `Análise` (`AnalyticsSubContent`), `Uso` (`UsageSubContent` com período `24h/7d/30d/Tudo`, 4 cards `Usuários/Sessões/Eventos/Duração média`, 5 abas `Eventos/Sistemas/Versões/Países/Dispositivos` e tabela paginada `Consumo de Banda HTTP (por hora)`), `Monitores` (`MonitorsSubContent` com cards de resumo, saúde dos bancos de dados, criação/exclusão e histórico), `Painel` (`DashboardSubContent` com Eventos/Visita, Taxa de Rejeição, Fontes de Tráfego, Mídia/Esportes e Principais Propriedades).
       - **Aplicativo:** `Ao Vivo` (`LiveSubContent`), `Usuários & Sessões` (`SessionsSubContent`), `Funis de Conversão` (`FunnelsSubContent` com período, 4 KPIs, Sugestões Rápidas, dropdown automático de etapas por app, progressão e detalhamento numérico), `Exportar` (`ExportSubContent` CSV + RustFS/S3), `Instruções` (`InstructionsSubContent` em `InstructionsContent.kt` com card Análise Web, Chave do Aplicativo, dropdown de 18 SDKs, link GitHub e blocos `1. Instalação`, `2. Inicialização`, `3. Rastreando Eventos`) e `Configurações` (`SettingsSubContent` com Geral/Chave, Alertas com teste Telegram/WhatsApp, Compartilhamento, Verificar Atualizações, Tema, Sair e Zona de Perigo).
    5. **Seletor de Aplicativos (`TelemetryCharts.kt`, `FormatUtils.kt`)**: `AppSelectorBottomSheet` utiliza `resolveAppCategory()` em paridade 1:1 com `app-categories.ts` (`APLICATIVOS ANDROID`, `WEB`, `SERVIDOR`, `OUTROS`).

---

## 4. Toolchain, Build, Assinatura e Publicação
- **Build Remoto (`build_remote.sh`):** Sincroniza o código para `srv01br` (`/root/builds/ricard_telemetry_native`) via `rsync` e executa `./gradlew clean assembleRelease --no-daemon --parallel --max-workers=8` no container `ghcr.io/cirruslabs/android-sdk:34`.
- **Otimização & Assinatura (`app/build.gradle.kts`, `app/proguard-rules.pro`):** `isMinifyEnabled = true`, `isShrinkResources = true` (R8 ativo preservando `com.ricardtech.telemetry.data.model.**`, `AptabaseApi`, construtores `AndroidViewModel(Application)`/`TelemetryViewModel`, `TypeToken`, `@SerializedName` e `kotlin.Metadata`), assinado com `ricardtech_1000anos.keystore` (v1 + v2).
- **Estabilidade de Inicialização (`MainActivity.kt`, `themes.xml`, `libs.versions.toml`):** `MainActivity` instancia `TelemetryViewModel` via `ViewModelProvider.AndroidViewModelFactory.getInstance(application)`, coleta estado com `collectAsState()` sob `composeBom = "2024.09.03"` (evitando o crash `CompositionLocal LocalLifecycleOwner not present` entre Compose 1.6 e Lifecycle 2.8.2) e utiliza `android:Theme.Material.NoActionBar` (`#07090F`).
- **Versionamento e Triplo-Push (`ricard-release.sh`):** Arquivos `.apk` e `.keystore` são ignorados no `.gitignore`; commits e tags são enviados simultaneamente para GitHub (`ricardtech/ricard-telemetry-native`), Forgejo (`RicardTech/ricard-telemetry-native`) e GitLab (`ricard-tech/ricard-telemetry-native`), anexando o APK assinado como asset de Release.
