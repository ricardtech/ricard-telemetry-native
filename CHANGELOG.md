# Changelog

Todas as alterações notáveis deste projeto serão documentadas neste arquivo.

O formato é baseado no [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e este projeto adere ao [Versionamento Semântico](https://semver.org/lang/pt-BR/).

---

## [1.3.1] - 12/12/2026

### Adicionado
- **Instruções de Integração Completas com 18 SDKs (`InstructionsContent.kt`)**:
  - Card **Análise Web** com snippet completo de auto-hospedagem (`page_view`, `page_exit`, UTM e `aptabaseTrack`) e botão **Copiar**.
  - Card **Chave de aplicativo** com cópia rápida.
  - Seletor dropdown com todos os **18 frameworks/SDKs** do painel web (`Android (Kotlin)`, `Apple (iOS / macOS / Swift)`, `Electron`, `Flutter`, `NativeScript`, `Next.js`, `.NET MAUI`, `Python`, `Unity Engine`, `React`, `React Native`, `Remix`, `Tauri`, `Unreal Engine`, `Vue`, `Nuxt.js`, `Web App (JS / TS)`, `Extensão de Navegador`) + botão **Ver no GitHub** e blocos estruturados **1. Instalação**, **2. Inicialização** e **3. Rastreando Eventos** com cópia individual.
- **Funis de Conversão em Paridade 1:1 (`MoreAndSubScreens.kt`)**:
  - Seletor de período (`Últimas 24h`, `Últimos 7 dias`, `Últimos 30 dias`), 4 cards de resumo (`Taxa Geral de Conversão`, `Entradas no Funil`, `Fluxos Concluídos`, `Maior Abandono`), **Sugestões Rápidas** (`Fluxo Principal`), dropdown automático por etapa populado com os eventos reais do app selecionado, botões **Adicionar Etapa** / **Remover** e **Detalhamento Numérico do Funil**.
- **Tela Uso em Paridade 1:1 (`MoreAndSubScreens.kt`, `TelemetryViewModel.kt`, `TelemetryModels.kt`)**:
  - Seletor de período (`24h`, `7d`, `30d`, `Todo o período`), 4 cards (`Usuários`, `Sessões`, `Eventos`, `Duração média`), 5 abas em **Recursos por categoria** (`Eventos`, `Sistemas`, `Versões`, `Países`, `Dispositivos`) e tabela paginada **Consumo de Banda HTTP (por hora)**.

### Corrigido
- **Agrupamento do Seletor de Aplicativos (`FormatUtils.kt`, `TelemetryCharts.kt`)**: Portado o algoritmo completo de `app-categories.ts` (`resolveAppCategory` com `EXPLICIT_APP_CATEGORIES` + inferência por regex e ordem `android`, `web`, `server`, `other`) para separar corretamente **APLICATIVOS ANDROID** (`Play Max`, `Max Vision`, `IBO One`, `IBO Player Pro`, `YouTivi`) de **WEB** (`CDN Proxy`, `DeskMax CRM`, `Loja de Aplicativos`, `Omni Gestor`, `Pay Hub`, `Painel Unificado`, `Vikunja - Ricard Tasks`).
- **Quebra Vertical de Porcentagem nos Funis (`MoreAndSubScreens.kt`)**: Aplicado `Modifier.weight(1f)` no nome da etapa e `maxLines = 1, softWrap = false` na porcentagem/contagem em `FunnelsSubContent`.

### 📊 Métricas de Código
- **Total**: **5.961 linhas** de código em **29 arquivos-fonte** (`19` `.kt` · `3` `.kts` · `7` `.xml`).

## [1.3.0] - 11/12/2026

### Adicionado
- **Gráfico Interativo com Horário Local (`TelemetryCharts.kt`, `FormatUtils.kt`, `OverviewScreen.kt`)**: Eixo X formatado para horário local (`HH:mm` / `dd/MM`), eixo Y com escalas, pontos visíveis na curva e tooltip interativo ao tocar no gráfico, além de correção de quebra de texto no botão `Sessões`.
- **Alternância Países / Regiões em Início (`OverviewScreen.kt`, `AptabaseApi.kt`)**: Adicionado seletor `Países | Regiões` consumindo `/api/_stats/top-regions`.
- **Painel Completo com Mídia e Esportes (`SportsClassifier.kt`, `MoreAndSubScreens.kt`)**: Portado `sports-classifier.ts` para Kotlin com abas **Principais Séries**, **Principais Filmes**, **Principais Canais**, **Campeonatos**, **Partidas**, **Vôlei** e **Canais de Jogos**.
- **Formulário Completo de Alertas (`MoreAndSubScreens.kt`, `TelemetryViewModel.kt`)**: Configuração e salvamento (`PUT /api/apps/{appId}/alerts`) de Telegram e WhatsApp (WhatsGo) em Configurações.
- **Instruções Multi-Plataforma (`MoreAndSubScreens.kt`)**: Seletor com código completo para Site Web (JS), Android (Kotlin), Node/Bun, Python e cURL.

### Corrigido
- **Linha do Tempo da Sessão em Chips Traduzidos (`ActivityScreen.kt`, `FormatUtils.kt`)**: Substituído o JSON cru por chips/etiquetas organizados com tradução de chaves técnicas (`install_id` → `ID de Instalação`, etc.).
- **Dispositivos Detalhados (`TelemetryModels.kt`, `MoreAndSubScreens.kt`)**: Alinhado `DeviceDetailedItem` ao contrato real (`name`, `devices`, `sessions`, `events`), corrigindo a exibição de `Desconhecido · 0`.
- **Usuários e Sessões (`MoreAndSubScreens.kt`)**: Corrigida a listagem para consumir `/api/_stats/activity-sessions` (`state.activities`) com filtro por Sistema Operacional.
- **Monitores (`MoreAndSubScreens.kt`)**: Corrigido alinhamento dos 3 cards de resumo e adicionados cabeçalhos separando Resumo, Saúde dos Bancos de Dados e Monitores.

### 📊 Métricas de Código
- **Total**: **5.080 linhas** de código em **28 arquivos-fonte** (`18` `.kt` · `3` `.kts` · `7` `.xml`).

## [1.2.2] - 11/12/2026

### Corrigido
- **Crash `CompositionLocal LocalLifecycleOwner not present` (`gradle/libs.versions.toml`, `MainActivity.kt`)**:
  - Causa raiz confirmada via `adb logcat`: incompatibilidade entre `composeBom = "2024.06.00"` (Compose UI `1.6.x`) e `lifecycle-runtime-compose:2.8.2` usando `collectAsStateWithLifecycle()`.
  - Atualizado `composeBom` para `2024.09.03` (Compose UI `1.7.x` com `LocalLifecycleOwner` unificado) e substituído `collectAsStateWithLifecycle()` por `collectAsState()` em `MainActivity.kt`.
- **Versão (`app/build.gradle.kts`, `build_remote.sh`)**: Atualizada para `1.2.2` (`versionCode = 10202`).

### 📊 Métricas de Código
- **Total**: **4.548 linhas** de código em **27 arquivos-fonte** (`17` `.kt` · `3` `.kts` · `7` `.xml`).

## [1.2.1] - 11/12/2026

### Corrigido
- **Crash Imediato na Inicialização (R8 / ViewModel / Tema)**:
  - Adicionadas regras ProGuard/R8 em `app/proguard-rules.pro` preservando construtores `<init>(android.app.Application)` de `AndroidViewModel`/`TelemetryViewModel`, interface `AptabaseApi`, anotações `@SerializedName`, `TypeToken` e `kotlin.Metadata`.
  - Passado `ViewModelProvider.AndroidViewModelFactory.getInstance(application)` explicitamente em `MainActivity.kt`.
  - Alterado tema base em `app/src/main/res/values/themes.xml` para `android:Theme.Material.NoActionBar` com fundo `#07090F`, compatível com `ComponentActivity` e `enableEdgeToEdge()`.
- **Versão (`app/build.gradle.kts`, `build_remote.sh`)**: Atualizada para `1.2.1` (`versionCode = 10201`).

### 📊 Métricas de Código
- **Total**: **4.549 linhas** de código em **27 arquivos-fonte** (`17` `.kt` · `3` `.kts` · `7` `.xml`).

## [1.2.0] - 11/12/2026

### Adicionado
- **Paridade Completa de Cards e Ações (`OverviewScreen.kt`, `MoreAndSubScreens.kt`, `AptabaseApi.kt`)**:
  - **Início**: Adicionado card de **Principais Países** com bandeiras e contagens.
  - **Painel do Aplicativo**: Tela dedicada com **Eventos / Visita**, **Taxa de Rejeição**, **Fontes de Tráfego** (`/api/_stats/traffic-sources`) e **Principais Propriedades** (`/api/_stats/top-props`).
  - **Monitores**: Cards de resumo (`Operacionais`, `Em Falha`, `Total`), **Saúde dos Bancos de Dados** (`/api/monitors/databases`), criação de monitor (`POST /api/monitors`), exclusão (`DELETE /api/monitors/{id}`) e histórico de disponibilidade (`GET /api/monitors/{id}/history`).
  - **Configurações**: Seção **Alertas e Notificações** com disparo de teste para **Telegram** e **WhatsApp** (`test-telegram`, `test-whatsgo`).

### Alterado
- **100% Português do Brasil (`strings.xml`, `LoginScreen.kt`, `ErrorsScreen.kt`, `MoreAndSubScreens.kt`, `UpdateDialog.kt`)**: Traduzidos integralmente todos os menus, botões, campos e mensagens (nome oficial `Ricard Tech — Telemetria e Análise`, `Instruções de Integração`, `Chave do Aplicativo`, `Rastreamento de Pilha`, `Biblioteca`, `Endereço do Servidor S3`, `Repositório`, `Chave de Acesso`, `Chave Secreta`, `Código`).
- **Versão (`app/build.gradle.kts`, `build_remote.sh`)**: Atualizada para `1.2.0` (`versionCode = 10200`).

### 📊 Métricas de Código
- **Total**: **4.545 linhas** de código em **27 arquivos-fonte** (`17` `.kt` · `3` `.kts` · `7` `.xml`).

## [1.1.0] - 11/12/2026

### Adicionado
- **Paridade 100% de Menus e Funções do Site (`MoreAndSubScreens.kt`, `AptabaseApi.kt`, `TelemetryViewModel.kt`)**: Adicionadas as seções **Painel**, **Uso**, **Funis de Conversão** (interativo por etapas), **Exportar** (CSV direto + configuração/sincronia RustFS/S3), **Instruções (SDK Web e Kotlin)**, **Monitores** e **Configurações** completas (Geral/App Key, Compartilhamento de equipe e Zona de Perigo).
- **Verificação de Atualizações via Loja de APK (`AppUpdateChecker.kt`, `UpdateDialog.kt`)**: Checagem automática ao abrir e botão manual em Configurações consultando `https://loja.ricardtv.top/app/version?package=com.ricardtech.telemetry`.
- **Logo Oficial e Exportação PNG (`logo_ricard_telemetry.png`)**: Ícone launcher (`ic_launcher_foreground.xml`, `ic_launcher_background.xml`), logo na tela de login (`RicardBrandLogoBadge`) e PNG 512×512 local idênticos ao `BrandLogo.vue` do site.
- **Documentação Completa e Governança (`DOCUMENTACAO_COMPLETA.md`, `README.md`)**: Documentação técnica integral da arquitetura, contratos REST e processo de build.

### Alterado
- **Nome Oficial e Version Code (`strings.xml`, `app/build.gradle.kts`)**: Atualizado para **`Ricard Tech — Telemetria & Analytics`**, versão `1.1.0` e `versionCode = 10100`.
- **Paleta Exata do Site (`Theme.kt`)**: Aplicada a paleta oficial Appwrite Blue do Aptabase Web (Dark `#07090F` / `#0E121B` / `#3B82F6` e Light `#FCFCFD` / `#FFFFFF` / `#2563EB`).

### Corrigido
- **Parsing de Rankings Top-N (`TelemetryModels.kt`)**: Corrigido `TopNItem` para `name` e `value` (conforme retorno real `/api/_stats/top-*` do backend Rust).

### 📊 Métricas de Código
- **Total**: **4.214 linhas** de código em **27 arquivos-fonte** (`17` `.kt` · `3` `.kts` · `7` `.xml`).

---

## [1.0.0] - 11/12/2026

### Adicionado
- **Versão Inicial Nativa (`com.ricardtech.telemetry`)**: Criação do aplicativo Android em Kotlin + Jetpack Compose + Material 3 com login persistente (`SessionCookieJar`), seletor global de aplicativo (`AppSelectorBottomSheet`), abas **Início** (KPIs + gráfico `Canvas` + consumo por app), **Atividade** (cards responsivos + badge de versão + Linha do Tempo da Sessão), **Erros** (cards + modal com stack trace) e **Mais** (Análise, Ao Vivo, Usuários e Sessões, Monitores, Configurações básicas).
- **Build Release Assinado**: Compilação remota no `srv01br` com R8/shrinkResources e assinatura `ricardtech_1000anos.keystore`.
