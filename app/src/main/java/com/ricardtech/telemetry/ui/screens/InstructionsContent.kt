package com.ricardtech.telemetry.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ricardtech.telemetry.ui.theme.PrimaryBlue
import com.ricardtech.telemetry.ui.theme.SuccessGreen
import com.ricardtech.telemetry.viewmodel.TelemetryUiState

private data class SdkFrameworkGuide(
    val id: String,
    val name: String,
    val repo: String,
    val title: String,
    val desc: String,
    val install: String,
    val init: String,
    val track: String
)

private fun buildFrameworkGuides(appKey: String, host: String): List<SdkFrameworkGuide> = listOf(
    SdkFrameworkGuide(
        id = "android",
        name = "Android (Kotlin)",
        repo = "https://github.com/aptabase/aptabase-kotlin",
        title = "SDK do Aptabase para Android (Kotlin)",
        desc = "SDK nativo leve para Android e Android TV com fila em memória e suporte a coroutines.",
        install = "implementation(\"com.github.aptabase:aptabase-kotlin:0.0.8\")",
        init = "Aptabase.instance.initialize(applicationContext, \"$appKey\", InitOptions(host = \"$host\"))",
        track = "Aptabase.instance.trackEvent(\"app_started\", mapOf(\"tela\" to \"Home\"))"
    ),
    SdkFrameworkGuide(
        id = "swift",
        name = "Apple (iOS / macOS / Swift)",
        repo = "https://github.com/aptabase/aptabase-swift",
        title = "SDK do Aptabase para Swift (iOS / macOS)",
        desc = "Pacote Swift Package Manager nativo para iOS, iPadOS e macOS.",
        install = "https://github.com/aptabase/aptabase-swift",
        init = "Aptabase.shared.initialize(appKey: \"$appKey\", with: InitOptions(host: \"$host\"))",
        track = "Aptabase.shared.trackEvent(\"app_started\", with: [\"screen\": \"Main\"])"
    ),
    SdkFrameworkGuide(
        id = "electron",
        name = "Electron",
        repo = "https://github.com/aptabase/aptabase-electron",
        title = "SDK do Aptabase para Electron",
        desc = "Telemetria para apps desktop Electron no processo principal e renderer.",
        install = "bun add @aptabase/electron",
        init = "import { initialize } from \"@aptabase/electron/main\";\ninitialize(\"$appKey\", { host: \"$host\" });",
        track = "import { trackEvent } from \"@aptabase/electron/main\";\ntrackEvent(\"app_started\");"
    ),
    SdkFrameworkGuide(
        id = "flutter",
        name = "Flutter",
        repo = "https://github.com/aptabase/aptabase_flutter",
        title = "SDK do Aptabase para Flutter",
        desc = "Plugin multiplataforma para Android, iOS, macOS, Windows e Linux.",
        install = "flutter pub add aptabase_flutter",
        init = "await Aptabase.init(\"$appKey\", InitOptions(host: \"$host\"));",
        track = "Aptabase.instance.trackEvent(\"app_started\", {\"plataforma\": \"flutter\"});"
    ),
    SdkFrameworkGuide(
        id = "nativescript",
        name = "NativeScript",
        repo = "https://github.com/nstudio/nativescript-plugins",
        title = "SDK do Aptabase para NativeScript",
        desc = "Plugin oficial para aplicativos NativeScript.",
        install = "ns plugin add @nstudio/nativescript-aptabase",
        init = "Aptabase.init(\"$appKey\", { host: \"$host\" });",
        track = "Aptabase.trackEvent(\"app_started\");"
    ),
    SdkFrameworkGuide(
        id = "nextjs",
        name = "Next.js",
        repo = "https://github.com/aptabase/aptabase-js/tree/main/packages/react",
        title = "SDK do Aptabase para React e Next.js",
        desc = "Um SDK ultraleve (menos de 1 kB) para integrar sua aplicação React / Next.js ao Aptabase com telemetria rápida, segura e focada em privacidade.",
        install = "bun add @aptabase/react",
        init = "import { AptabaseProvider } from \"@aptabase/react\";\n\nexport default function RootLayout({ children }: { children: React.ReactNode }) {\n  return (\n    <AptabaseProvider appKey=\"$appKey\" options={{ host: \"$host\" }}>\n      {children}\n    </AptabaseProvider>\n  );\n}",
        track = "import { useAptabase } from \"@aptabase/react\";\n\nexport function MeuBotao() {\n  const { trackEvent } = useAptabase();\n  return <button onClick={() => trackEvent(\"botao_clicado\")}>Clique Aqui</button>;\n}"
    ),
    SdkFrameworkGuide(
        id = "maui",
        name = ".NET MAUI",
        repo = "https://github.com/aptabase/aptabase-maui",
        title = "SDK do Aptabase para .NET MAUI",
        desc = "Pacote NuGet para aplicações .NET MAUI.",
        install = "dotnet add package Aptabase.Maui",
        init = "builder.Services.AddAptabase(\"$appKey\", options => { options.Host = \"$host\"; });",
        track = "_aptabase.TrackEvent(\"app_started\");"
    ),
    SdkFrameworkGuide(
        id = "python",
        name = "Python",
        repo = "https://github.com/aptabase/aptabase-python",
        title = "SDK do Aptabase para Python",
        desc = "Cliente Python para scripts, CLIs e backends.",
        install = "pip install aptabase",
        init = "from aptabase import Aptabase\nclient = Aptabase(\"$appKey\", host=\"$host\")",
        track = "client.track(\"app_started\", {\"env\": \"production\"})"
    ),
    SdkFrameworkGuide(
        id = "unity",
        name = "Unity Engine",
        repo = "https://github.com/aptabase/aptabase-unity",
        title = "SDK do Aptabase para Unity",
        desc = "Pacote UPM para jogos e apps em Unity.",
        install = "https://github.com/aptabase/aptabase-unity.git",
        init = "Aptabase.Init(\"$appKey\", new InitOptions { Host = \"$host\" });",
        track = "Aptabase.TrackEvent(\"level_started\");"
    ),
    SdkFrameworkGuide(
        id = "react",
        name = "React",
        repo = "https://github.com/aptabase/aptabase-js/tree/main/packages/react",
        title = "SDK do Aptabase para React",
        desc = "Provider e hook useAptabase() para SPAs React.",
        install = "bun add @aptabase/react",
        init = "<AptabaseProvider appKey=\"$appKey\" options={{ host: \"$host\" }}>{children}</AptabaseProvider>",
        track = "const { trackEvent } = useAptabase();\ntrackEvent(\"evento_teste\");"
    ),
    SdkFrameworkGuide(
        id = "react-native",
        name = "React Native",
        repo = "https://github.com/aptabase/aptabase-react-native",
        title = "SDK do Aptabase para React Native",
        desc = "SDK nativo para apps React Native & Expo.",
        install = "bun add @aptabase/react-native",
        init = "import Aptabase from \"@aptabase/react-native\";\nAptabase.init(\"$appKey\", { host: \"$host\" });",
        track = "Aptabase.trackEvent(\"app_started\");"
    ),
    SdkFrameworkGuide(
        id = "remix",
        name = "Remix",
        repo = "https://github.com/aptabase/aptabase-js/tree/main/packages/react",
        title = "SDK do Aptabase para Remix",
        desc = "Integração React para aplicações Remix.",
        install = "bun add @aptabase/react",
        init = "<AptabaseProvider appKey=\"$appKey\" options={{ host: \"$host\" }}><Outlet /></AptabaseProvider>",
        track = "trackEvent(\"page_action\");"
    ),
    SdkFrameworkGuide(
        id = "tauri",
        name = "Tauri",
        repo = "https://github.com/aptabase/tauri-plugin-aptabase",
        title = "Plugin Oficial do Aptabase para Tauri (Rust)",
        desc = "Plugin nativo em Rust para aplicativos desktop Tauri 2.",
        install = "cargo add tauri-plugin-aptabase",
        init = "tauri::Builder::default().plugin(tauri_plugin_aptabase::Builder::new(\"$appKey\").with_options(InitOptions { host: Some(\"$host\".into()) }).build())",
        track = "app.track_event(\"app_started\", None);"
    ),
    SdkFrameworkGuide(
        id = "unreal",
        name = "Unreal Engine",
        repo = "https://github.com/aptabase/aptabase-unreal",
        title = "Plugin do Aptabase para Unreal Engine",
        desc = "Integração C++/Blueprints para Unreal Engine.",
        install = "Adicionar módulo Aptabase ao projeto Unreal",
        init = "UAptabase::Initialize(\"$appKey\", \"$host\");",
        track = "UAptabase::TrackEvent(\"game_started\");"
    ),
    SdkFrameworkGuide(
        id = "vue",
        name = "Vue",
        repo = "https://github.com/aptabase/aptabase-js/tree/main/packages/vue",
        title = "SDK do Aptabase para Vue 3",
        desc = "Plugin e composable oficial para Vue 3.",
        install = "bun add @aptabase/vue",
        init = "app.use(createAptabase({ appKey: \"$appKey\", options: { host: \"$host\" } }))",
        track = "const { trackEvent } = useAptabase();\ntrackEvent(\"botao_clicado\");"
    ),
    SdkFrameworkGuide(
        id = "nuxtjs",
        name = "Nuxt.js",
        repo = "https://github.com/aptabase/aptabase-js/tree/main/packages/nuxt",
        title = "Módulo do Aptabase para Nuxt",
        desc = "Módulo oficial Nuxt 3/4 com configuração automática.",
        install = "bun add @aptabase/nuxt",
        init = "export default defineNuxtConfig({ modules: [\"@aptabase/nuxt\"], aptabase: { appKey: \"$appKey\", options: { host: \"$host\" } } });",
        track = "useTrackEvent(\"acao\");"
    ),
    SdkFrameworkGuide(
        id = "webapp",
        name = "Web App (JS / TS)",
        repo = "https://github.com/aptabase/aptabase-js/tree/main/packages/web",
        title = "SDK do Aptabase para Web (JS / TS)",
        desc = "SDK universal JavaScript/TypeScript sem dependências.",
        install = "bun add @aptabase/web",
        init = "import { init } from \"@aptabase/web\";\ninit(\"$appKey\", { host: \"$host\" });",
        track = "import { trackEvent } from \"@aptabase/web\";\ntrackEvent(\"evento\");"
    ),
    SdkFrameworkGuide(
        id = "browser",
        name = "Extensão de Navegador (Chrome / Edge / Firefox)",
        repo = "https://github.com/aptabase/aptabase-js/tree/main/packages/browser",
        title = "SDK para Extensões de Navegador",
        desc = "Compatível com Manifest V3 (Service Workers).",
        install = "bun add @aptabase/browser",
        init = "import { init } from \"@aptabase/browser\";\ninit(\"$appKey\", { host: \"$host\" });",
        track = "trackEvent(\"extension_opened\");"
    )
)

@Composable
fun InstructionsSubContent(state: TelemetryUiState) {
    val app = state.selectedApp ?: return
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val host = state.baseUrl.trimEnd('/')
    val frameworks = remember(app.appKey, host) { buildFrameworkGuides(app.appKey, host) }
    var selectedId by remember(app.id) { mutableStateOf("nextjs") }
    var dropdownOpen by remember { mutableStateOf(false) }
    var copiedTag by remember { mutableStateOf<String?>(null) }

    val currentFw = frameworks.find { it.id == selectedId } ?: frameworks.first()

    val webSnippet = remember(app.appKey, host) {
        """<!-- Aptabase Web Analytics (auto-hospedado) -->
<script>
(function () {
  var CHAVE = '${app.appKey}';
  var HOST = '$host';
  var sessao = sessionStorage.getItem('aptabase_sid') || (crypto.randomUUID ? crypto.randomUUID() : String(Date.now()));
  sessionStorage.setItem('aptabase_sid', sessao);
  var inicio = Date.now();
  var ultimaPagina = '';

  function obterUtm() {
    var q = new URLSearchParams(window.location.search);
    return {
      origem: q.get('utm_source') || '',
      meio: q.get('utm_medium') || '',
      campanha: q.get('utm_campaign') || ''
    };
  }

  function enviar(nome, props, keepAlive) {
    fetch(HOST + '/api/v0/event', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'App-Key': CHAVE },
      credentials: 'omit',
      keepalive: !!keepAlive,
      body: JSON.stringify({
        timestamp: new Date().toISOString(),
        sessionId: sessao,
        eventName: nome,
        systemProps: { osName: 'Web', sdkVersion: 'aptabase-web@ricardtech' },
        props: props || {}
      })
    }).catch(function () {});
  }

  function registrarPageView() {
    var pagina = window.location.pathname + window.location.search;
    if (pagina === ultimaPagina) return;
    ultimaPagina = pagina;
    var utm = obterUtm();
    enviar('page_view', {
      'Referrer': document.referrer || '',
      'Página': window.location.pathname,
      'Hostname': window.location.hostname,
      'Título': document.title || '',
      'Resolução': window.screen.width + 'x' + window.screen.height,
      'Origem': utm.origem,
      'Meio': utm.meio,
      'Campanha': utm.campanha
    });
  }

  registrarPageView();
  window.addEventListener('popstate', registrarPageView);
  document.addEventListener('visibilitychange', function () {
    if (document.visibilityState === 'hidden') {
      enviar('page_exit', {
        'Página': window.location.pathname,
        'Hostname': window.location.hostname,
        'Tempo na página (s)': Math.max(1, Math.round((Date.now() - inicio) / 1000))
      }, true);
    }
  });
  window.aptabaseTrack = function (nome, props) { enviar(nome, props, false); };
})();
</script>"""
    }

    fun copy(tag: String, text: String) {
        clipboard.setText(AnnotatedString(text))
        copiedTag = tag
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PrimaryBlue.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Code, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(18.dp))
                            }
                            Column {
                                Text("Análise Web", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "Adicione este script no <head> de qualquer site para instrumentar ${app.name}.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        OutlinedButton(onClick = { copy("script", webSnippet) }) {
                            Icon(
                                if (copiedTag == "script") Icons.Default.Check else Icons.Default.ContentCopy,
                                contentDescription = null,
                                tint = if (copiedTag == "script") SuccessGreen else LocalContentColor.current,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (copiedTag == "script") "Copiado" else "Copiar")
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = webSnippet,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 220.dp)
                                .horizontalScroll(rememberScrollState())
                                .padding(12.dp)
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Chave de aplicativo para ${app.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(app.appKey, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { copy("key", app.appKey) }) {
                            Icon(
                                if (copiedTag == "key") Icons.Default.Check else Icons.Default.ContentCopy,
                                contentDescription = "Copiar chave",
                                tint = if (copiedTag == "key") SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        "É utilizada pelo SDK para identificar o seu aplicativo.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { dropdownOpen = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = currentFw.name,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null)
                        }
                    }

                    DropdownMenu(
                        expanded = dropdownOpen,
                        onDismissRequest = { dropdownOpen = false },
                        modifier = Modifier.heightIn(max = 360.dp)
                    ) {
                        frameworks.forEach { fw ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = fw.name,
                                        fontWeight = if (fw.id == currentFw.id) FontWeight.Bold else FontWeight.Normal,
                                        color = if (fw.id == currentFw.id) PrimaryBlue else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                onClick = {
                                    selectedId = fw.id
                                    dropdownOpen = false
                                }
                            )
                        }
                    }
                }

                TextButton(
                    onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(currentFw.repo))) }
                    }
                ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Ver no GitHub", maxLines = 1, softWrap = false)
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(currentFw.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(currentFw.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        item {
            InstructionStepCard(
                title = "1. Instalação",
                code = currentFw.install,
                copied = copiedTag == "install",
                onCopy = { copy("install", currentFw.install) }
            )
        }

        item {
            InstructionStepCard(
                title = "2. Inicialização",
                code = currentFw.init,
                copied = copiedTag == "init",
                onCopy = { copy("init", currentFw.init) }
            )
        }

        item {
            InstructionStepCard(
                title = "3. Rastreando Eventos",
                code = currentFw.track,
                copied = copiedTag == "track",
                onCopy = { copy("track", currentFw.track) }
            )
        }
    }
}

@Composable
private fun InstructionStepCard(
    title: String,
    code: String,
    copied: Boolean,
    onCopy: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                TextButton(onClick = onCopy) {
                    Icon(
                        if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                        contentDescription = null,
                        tint = if (copied) SuccessGreen else LocalContentColor.current,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (copied) "Copiado" else "Copiar")
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Text(
                    text = code,
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp)
                )
            }
        }
    }
}
