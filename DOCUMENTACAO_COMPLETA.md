# Documentação Técnica Completa — Ricard Tech — Telemetria & Analytics (Android Nativo)

## 1. Visão Geral e Propósito
O **Ricard Tech — Telemetria & Analytics** (`com.ricardtech.telemetry`) é o aplicativo Android nativo oficial para observabilidade, telemetria, análise de uso, monitoramento de erros e gerenciamento de aplicações do servidor **Aptabase** (`https://telemetry.ricardtech.top`).

- **Versão Atual:** `1.1.0` (`versionCode = 10100`)
- **Pacote (`applicationId`):** `com.ricardtech.telemetry`
- **SDK:** `minSdk 24` · `targetSdk 34` · `compileSdk 34` · JVM 17
- **Stack:** Kotlin 2.0 + Jetpack Compose (BOM `2024.06.00`) + Material 3 + Retrofit 2.11 + OkHttp 4.12 + DataStore Preferences 1.1.1

---

## 2. Identidade Visual e Design System
- **Nome Oficial:** `Ricard Tech — Telemetria & Analytics` (`strings.xml`).
- **Ícone e Logo (`ic_launcher_foreground.xml`, `ic_launcher_background.xml`, `RicardBrandLogoBadge`, `logo_ricard_telemetry.png`):**
  - Idêntica à logo web do Aptabase (`BrandLogo.vue`): quadrado arredondado com gradiente azul (`#2563EB` → `#60A5FA`), traço de pulso de telemetria branco e ponto indicador no canto superior direito.
- **Paleta de Cores (`ui/theme/Theme.kt` — Appwrite Blue):**
  - **Modo Escuro (padrão):** Fundo `#07090F`, Superfície `#0E121B`, Card `#141925`, Borda `#1E2430`, Primário Azul `#3B82F6`, Secundário `#60A5FA`, Sucesso `#2EB872`, Alerta `#F59E0B`, Erro `#DC2626`.
  - **Modo Claro:** Fundo `#FCFCFD`, Superfície/Card `#FFFFFF`, Card variante `#F3F4F8`, Borda `#E2E6EE`, Primário Azul `#2563EB`.

---

## 3. Arquitetura de Módulos e Camadas

### 3.1 Camada de Rede e Persistência (`data/`)
- **`data/api/AptabaseApi.kt`**: Interface Retrofit mapeando integralmente os contratos REST do backend Rust do Aptabase:
  - Autenticação: `POST /api/_auth/login`, `GET /api/_auth/me`, `POST /api/_auth/signout`, `GET /api/version`.
  - Aplicações & Equipe: `GET/POST /api/_apps`, `PUT/DELETE /api/_apps/{appId}`, `GET/PUT/DELETE /api/_apps/{appId}/shares`.
  - Estatísticas & Telemetria: `/api/_stats/metrics`, `/api/_stats/periodic`, `/api/_stats/bandwidth`, `/api/_stats/live-sessions`, `/api/_stats/activity-sessions`, `/api/_stats/historical-sessions`, `/api/_stats/live-session-details`, `/api/_stats/top-countries`, `/api/_stats/top-operatingsystems`, `/api/_stats/top-appversions`, `/api/_stats/top-events`, `/api/_stats/top-devices-detailed`, `/api/_stats/engagement`.
  - Erros, Alertas, Monitores e Exportação: `/api/v0/apps/{appId}/errors`, `/api/v0/apps/{appId}/errors/{errorId}`, `/api/apps/{appId}/alerts`, `/api/monitors`, `/api/apps/{appId}/export/s3`, `/api/apps/{appId}/export/s3/sync`.
- **`data/api/RetrofitClient.kt`**: Cliente OkHttp singleton com `SessionCookieJar`, timeouts explícitos (`15s` connect / `25s` read / `15s` write) e cache seguro de instância por `baseUrl`.
- **`data/prefs/SessionCookieJar.kt`**: `CookieJar` persistente em `SharedPreferences` garantindo continuidade da sessão `HttpOnly` após reiniciar o aplicativo.
- **`data/prefs/PrefsManager.kt`**: Persistência assíncrona via Jetpack DataStore (`baseUrl`, `selectedAppId`, `darkMode`).
- **`data/updater/AppUpdateChecker.kt`**: Consulta oficial OTA à **Loja de APK** (`https://loja.ricardtv.top/app/version?package=com.ricardtech.telemetry`), comparando `versionCode` e `versionName` semântico.

### 3.2 Estado e Regras de Negócio (`viewmodel/TelemetryViewModel.kt`)
- Coordena chamadas paralelas (`coroutineScope` + `async`) para consolidar métricas globais (`Todos os Aplicativos`) ou do app selecionado nos períodos `24h`, `7d` e `30d`.
- Garante que nenhuma seção específica de app (`Configurações`, `Painel`, `Ao Vivo`, `Funis`, `Exportar`, `Instruções`) seja aberta em um app aleatório quando `selectedAppId` estiver vazio — solicitando explicitamente a escolha do app via `AppSelectorBottomSheet`.

### 3.3 Interface Jetpack Compose (`ui/`)
- **Barra Superior (`TopAppBar`)**: Seletor global de aplicativo sempre acessível + botão de atualização.
- **Barra Inferior (`NavigationBar` — 4 abas):**
  1. **Início (`OverviewScreen.kt`)**: Filtro `24h`/`7d`/`30d`, 4 cards de KPI (`Banda Total`, `Eventos`, `Usuários Diários`, `Sessões + Ao Vivo`), gráfico nativo `Canvas` (`ActivityLineChart`) e cards clicáveis de **Consumo por aplicativo**.
  2. **Atividade (`ActivityScreen.kt`)**: Cards responsivos (sem scroll horizontal) com usuário, bandeira/região, dispositivo/SO, badge de versão do app, IP, eventos/duração e paginação; ao tocar abre `SessionTimelineBottomSheet`.
  3. **Erros (`ErrorsScreen.kt`)**: Filtros por severidade (`Todos`, `Fatal / Crítico`, `Erro`, `Aviso`) e cards clicáveis que abrem o `ErrorDetailBottomSheet` com mensagem completa, stack trace, botões de **Copiar** e atalho **Ver Sessão na Linha do Tempo**.
  4. **Mais (`MoreAndSubScreens.kt`)**: Hub organizado em cards com 100% das seções do console web: **Análise**, **Uso**, **Monitores**, **Painel**, **Ao Vivo**, **Usuários e Sessões**, **Funis de Conversão**, **Exportar** (CSV direto + S3/RustFS), **Instruções (SDK)** e **Configurações** (Geral/App Key, Compartilhamento, **Verificar Atualizações via Loja de APK**, Tema e Zona de Perigo).

---

## 4. Toolchain, Build e Assinatura
- **Compilação Remota (`build_remote.sh`)**: Sincroniza o código para `srv01br` via `rsync` e executa `./gradlew clean assembleRelease --no-daemon --parallel --max-workers=8` dentro do container `ghcr.io/cirruslabs/android-sdk:34`.
- **Release (`app/build.gradle.kts`)**: `isMinifyEnabled = true`, `isShrinkResources = true` (R8 + ProGuard preservando modelos Gson em `com.ricardtech.telemetry.data.model.**`), assinado com `ricardtech_1000anos.keystore` (v1 + v2).
- **Governança de Artefatos**: Arquivos `.apk` e `.keystore` são ignorados no `.gitignore`; o APK assinado é publicado exclusivamente como asset de Release via `ricard-release.sh`.
