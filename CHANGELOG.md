# Changelog

Todas as alterações notáveis deste projeto serão documentadas neste arquivo.

O formato é baseado no [Keep a Changelog](https://keepachangelog.com/pt-BR/1.1.0/) e este projeto adere ao [Versionamento Semântico](https://semver.org/lang/pt-BR/).

---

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
