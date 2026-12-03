package com.nickwoluff.credex

import android.os.Bundle
import android.graphics.Color
import android.webkit.WebSettings
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.CookieManager
import android.webkit.WebStorage
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.IconButton as MiuixIconButton
import top.yukonga.miuix.kmp.basic.Scaffold as MiuixScaffold
import top.yukonga.miuix.kmp.basic.TopAppBar as MiuixTopAppBar
import top.yukonga.miuix.kmp.glass.GlassIconButton
import top.yukonga.miuix.kmp.glass.GlassTopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.symbol.toImageVector

/**
 * Shared in-app login chrome. Authentication remains inside each concrete activity;
 * this class only owns theme-aware navigation and status.
 */
abstract class LoginSurfaceActivity : ComponentActivity() {
    protected lateinit var webView: WebView
    protected var loginStatus by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
    }

    protected fun showLoginSurface(
        title: String,
        onRetry: () -> Unit,
    ) {
        // Configure the WebView before Compose mounts it. Calling loadUrl does not require the
        // view to be attached; waiting for attachment can leave a login page permanently blank
        // on devices where AndroidView is laid out in a later frame.
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadsImagesAutomatically = true
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(false)
            userAgentString = userAgentString.replace("; wv", "")
        }
        webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, true)
        webView.setBackgroundColor(Color.WHITE)
        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                super.onProgressChanged(view, newProgress)
                if (newProgress >= 70) ensureDocumentViewport(view)
            }
        }
        setContent {
            val style = DashboardPreferences.uiStyle(this@LoginSurfaceActivity)
            val miuixMaterialStyle = DashboardPreferences.miuixMaterialStyle(this@LoginSurfaceActivity)
            CredexTheme(
                style = style,
                dynamicColor = DashboardPreferences.materialDynamicColor(this@LoginSurfaceActivity),
                themeMode = DashboardPreferences.themeMode(this@LoginSurfaceActivity),
                materialAccent = DashboardPreferences.materialAccent(this@LoginSurfaceActivity),
                materialPaletteStyle = DashboardPreferences.materialPaletteStyle(this@LoginSurfaceActivity),
            ) {
                LoginSurface(
                    style = style,
                    miuixMaterialStyle = miuixMaterialStyle,
                    title = title,
                    status = loginStatus,
                    onBack = ::finish,
                    onRetry = onRetry,
                    webView = webView,
                )
            }
        }
    }

    /** Queue navigation on the WebView looper without depending on Compose layout timing. */
    protected fun loadLoginUrl(url: String) {
        if (url.isBlank() || isFinishing || isDestroyed) return
        webView.post {
            if (!isFinishing && !isDestroyed) {
                webView.loadUrl(url)
            }
        }
    }

    /**
     * Android WebView cookies are process-global. Clear them before starting a
     * new service-card login so a second account cannot inherit the first card's
     * session. The returned session is persisted only by that card's repository
     * record after the platform-specific login completes.
     */
    protected fun clearLoginSessionData(onCleared: () -> Unit) {
        clearLoginSessionData(emptyList(), onCleared)
    }

    /** Clear only the selected provider's WebStorage origins plus the shared cookie jar. */
    protected fun clearLoginSessionData(origins: List<String>, onCleared: () -> Unit) {
        if (isFinishing || isDestroyed) return
        val finish = {
            if (!isFinishing && !isDestroyed) onCleared()
        }
        origins.distinct().forEach { origin -> WebStorage.getInstance().deleteOrigin(origin) }
        CookieManager.getInstance().removeAllCookies { finish() }
    }

    /**
     * Some provider pages resolve CSS viewport units to zero in Android WebView. Their content
     * loads successfully but h-full containers collapse and appear as a white page.
     */
    private fun ensureDocumentViewport(view: WebView) {
        view.evaluateJavascript(
            """
            (() => {
              const repair = () => {
                const root = document.documentElement;
                const body = document.body;
                if (!root || !body || (root.clientHeight > 1 && body.clientHeight > 1)) return;

                const height = Math.ceil(Math.max(
                  window.innerHeight || 0,
                  window.visualViewport?.height || 0,
                  root.scrollHeight || 0,
                  body.scrollHeight || 0,
                ));
                if (height <= 1) return;

                const pixelHeight = height + 'px';
                for (const node of [root, body]) {
                  node.style.setProperty('height', pixelHeight, 'important');
                  node.style.setProperty('min-height', pixelHeight, 'important');
                }
              };

              repair();
              requestAnimationFrame(repair);
              setTimeout(repair, 160);
              setTimeout(repair, 600);
              setTimeout(repair, 1200);
            })();
            """.trimIndent(),
            null,
        )
    }
}

@Composable
private fun LoginSurface(
    style: UiStyle,
    miuixMaterialStyle: MiuixMaterialStyle,
    title: String,
    status: String,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    webView: WebView,
) {
    if (style == UiStyle.MIUIX) {
        val isSoftGlass = miuixMaterialStyle == MiuixMaterialStyle.SOFT_GLASS
        MiuixScaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (isSoftGlass) {
                    // WebView uses a platform hardware overlay. Capturing it in a Miuix
                    // backdrop can trap HyperOS' Vulkan renderer while replaying drawVk.
                    GlassTopAppBar(
                        title = title,
                        navigationIcon = {
                            GlassIconButton(onClick = onBack) {
                                Icon(MiuixIcons.Symbol.Back.toImageVector(), contentDescription = "返回")
                            }
                        },
                        actions = {
                            GlassIconButton(onClick = onRetry) {
                                Icon(MiuixIcons.Symbol.Refresh.toImageVector(), contentDescription = "重新加载")
                            }
                        },
                    )
                } else {
                    MiuixTopAppBar(
                        defaultWindowInsetsPadding = false,
                        title = title,
                        navigationIcon = {
                            MiuixIconButton(onClick = onBack) {
                                Icon(MiuixIcons.Symbol.Back.toImageVector(), contentDescription = "返回")
                            }
                        },
                        actions = {
                            MiuixIconButton(onClick = onRetry) {
                                Icon(MiuixIcons.Symbol.Refresh.toImageVector(), contentDescription = "重新加载")
                            }
                        },
                    )
                }
            },
        ) { padding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                LoginWebContent(status, webView, softGlass = isSoftGlass)
            }
        }
    } else {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                        }
                    },
                    actions = {
                        IconButton(onClick = onRetry) {
                            Icon(Icons.Filled.Refresh, contentDescription = "重新加载")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = MaterialTheme.colorScheme.background,
                    ),
                )
            },
        ) { padding ->
            LoginWebContent(status, webView, Modifier.padding(padding))
        }
    }
}

@Composable
private fun LoginWebContent(
    status: String,
    webView: WebView,
    modifier: Modifier = Modifier,
    softGlass: Boolean = false,
) {
    Column(modifier = modifier.fillMaxSize()) {
        if (softGlass) {
            MiuixCard(modifier = Modifier.fillMaxWidth()) {
                StatusText(status)
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                StatusText(status)
            }
        }
        AndroidView(
            factory = { webView },
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
    }
}

@Composable
private fun StatusText(status: String) {
    Text(
        text = status,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}
