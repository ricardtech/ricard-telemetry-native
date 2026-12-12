# Ricard Tech — Telemetria e Análise (Android Nativo)

![Versão](https://img.shields.io/badge/vers%C3%A3o-v1.3.1-2563eb?style=flat-square)
![Version Code](https://img.shields.io/badge/versionCode-10301-3b82f6?style=flat-square)
![Stack](https://img.shields.io/badge/Kotlin-Jetpack%20Compose%20%2B%20Material%203-10b981?style=flat-square)

Aplicativo Android nativo oficial para o console de telemetria **Aptabase** (`https://telemetry.ricardtech.top`), desenvolvido em **Kotlin + Jetpack Compose + Material 3** com paridade completa de recursos do painel web, layout 100% mobile-first em cards e verificação automática de atualizações via **Loja de APK** (`loja.ricardtv.top`).

## Recursos Principais
- **Seletor Global de Aplicativos**: Alterne entre `Todos os Aplicativos` ou qualquer app categorizado com 1 toque pelo topo.
- **Início**: KPIs consolidados (`Banda Total`, `Eventos`, `Usuários Diários`, `Sessões + Ao Vivo`), gráfico nativo `Canvas` e cards clicáveis de consumo por app.
- **Atividade & Linha do Tempo**: Lista em cards responsivos com usuário, país/região, dispositivo/SO, versão do app, IP e abertura da Linha do Tempo da Sessão.
- **Erros & Falhas**: Filtros por severidade e modal completo com mensagem, stack trace, cópia rápida e link para a sessão.
- **Menu Completo (`Mais`)**: Painel, Análise, Uso (4 cards + 5 abas + Banda HTTP), Monitores, Ao Vivo, Usuários & Sessões, Funis de Conversão (seleção automática de etapas por app), Exportar (CSV + RustFS/S3), Instruções (18 SDKs + Análise Web) e Configurações completas + **Verificar Atualizações**.

## Compilação Remota (Release Assinado)
```bash
./build_remote.sh
```
O script sincroniza o código para o servidor `srv01br` e gera o APK assinado `Ricard_Telemetry_v1.3.1_Release.apk` usando `ghcr.io/cirruslabs/android-sdk:34`.

## Documentação Completa
Consulte [DOCUMENTACAO_COMPLETA.md](DOCUMENTACAO_COMPLETA.md) para detalhes de arquitetura, endpoints REST, design system e governança.
