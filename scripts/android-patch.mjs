// Android shell patch — runs in CI right after `npx cap add android` / `cap sync`.
//
// 1) Back button: hand it to the web app first via window.appBack(). The web app returns
//    true when it handled the back (went back a screen, closed the side menu) and false on
//    the home screen — only then does Android close the app.
// 2) No white flash: dark #0d2017 window + splash background, and the same colour on the
//    WebView itself.
// 3) Performance: hardware acceleration, hardware layer for the WebView, storage/cache/JS
//    settings, large heap, and WebView debugging off in release builds.
// 4) If a signing keystore is committed at android-keystore/minbar-release.jks, sign the
//    release build (minified + resource-shrunk) and mark the build variant as `release`.
//
// Idempotent: safe to run on every build.
import fs from 'node:fs';
import path from 'node:path';

const BG = '#0d2017';
const cfg = JSON.parse(fs.readFileSync('capacitor.config.json', 'utf8'));
const appId = cfg.appId;

const androidDir = 'android';
const resDir = path.join(androidDir, 'app/src/main/res');
const pkgDir = path.join(androidDir, 'app/src/main/java', ...appId.split('.'));
const keystoreSrc = path.join('android-keystore', 'minbar-release.jks');
const keystoreDest = path.join(androidDir, 'app/minbar-release.jks');
const hasKeystore = fs.existsSync(keystoreSrc);

// ---- 1) MainActivity -------------------------------------------------------
const mainActivity = `package ${appId};

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    private static final String BACKGROUND = "${BG}";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WebView webView = currentWebView();
        if (webView == null) {
            return;
        }
        // no white flash: paint the web view dark before the page loads
        webView.setBackgroundColor(Color.parseColor(BACKGROUND));
        webView.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        // release build -> no remote debugging
        boolean debuggable = (getApplicationInfo().flags
            & android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0;
        if (!debuggable) {
            WebView.setWebContentsDebuggingEnabled(false);
        }
    }

    /**
     * Back button / back gesture: ask the web app first.
     * window.appBack() returns true when the web app handled it (went back a screen,
     * closed the side menu) and false on the home screen.
     */
    @Override
    public void onBackPressed() {
        WebView webView = currentWebView();
        if (webView == null) {
            super.onBackPressed();
            return;
        }
        webView.evaluateJavascript(
            "(window.appBack && window.appBack()) === true",
            value -> {
                boolean handled = value != null && value.replace("\\"", "").equals("true");
                if (!handled) {
                    runOnUiThread(this::closeApp);
                }
            }
        );
    }

    private WebView currentWebView() {
        return getBridge() != null ? getBridge().getWebView() : null;
    }

    private void closeApp() {
        super.onBackPressed();
    }
}
`;
fs.mkdirSync(pkgDir, { recursive: true });
fs.writeFileSync(path.join(pkgDir, 'MainActivity.java'), mainActivity);
console.log('patched MainActivity.java (back -> window.appBack, dark webview, perf settings)');

// ---- 2) Colours + themes ---------------------------------------------------
fs.writeFileSync(
  path.join(resDir, 'values/minbar_colors.xml'),
  `<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="minbar_background">${BG}</color>
</resources>
`
);

const stylesPath = path.join(resDir, 'values/styles.xml');
let styles = fs.readFileSync(stylesPath, 'utf8');
styles = styles.replace(
  /<style name="AppTheme\.NoActionBar"[^>]*>([\s\S]*?)<\/style>/,
  (_m, body) =>
    `<style name="AppTheme.NoActionBar" parent="Theme.AppCompat.DayNight.NoActionBar">${body.trimEnd()}\n` +
    `        <item name="android:windowBackground">@color/minbar_background</item>\n    </style>`
);
styles = styles.replace(
  '<item name="android:background">@drawable/splash</item>',
  '<item name="android:background">@color/minbar_background</item>'
);
styles = styles.replace(
  /<style name="AppTheme\.NoActionBarLaunch"[^>]*>([\s\S]*?)<\/style>/,
  (_m, body) =>
    `<style name="AppTheme.NoActionBarLaunch" parent="Theme.SplashScreen">${body.trimEnd()}\n` +
    `        <item name="android:windowBackground">@color/minbar_background</item>\n` +
    `        <item name="android:windowSplashScreenBackground">@color/minbar_background</item>\n` +
    `        <item name="windowSplashScreenBackground">@color/minbar_background</item>\n    </style>`
);
fs.writeFileSync(stylesPath, styles);
if (!styles.includes('minbar_background') || !styles.includes('windowSplashScreenBackground')) {
  throw new Error('styles.xml patch did not apply — template changed?');
}
console.log('patched styles.xml (window + splash background ' + BG + ')');

// ---- 3) Manifest: hardware acceleration + large heap -----------------------
const manifestPath = path.join(androidDir, 'app/src/main/AndroidManifest.xml');
let manifest = fs.readFileSync(manifestPath, 'utf8');
if (!manifest.includes('android:largeHeap')) {
  manifest = manifest.replace('<application\n', '<application\n        android:largeHeap="true"\n');
}
if (!manifest.includes('android:hardwareAccelerated')) {
  manifest = manifest.replace(
    '<activity\n',
    '<activity\n            android:hardwareAccelerated="true"\n'
  );
}
fs.writeFileSync(manifestPath, manifest);
console.log('patched AndroidManifest.xml (largeHeap, hardwareAccelerated)');

// ---- 4) Signing + release build type ---------------------------------------
const gradlePath = path.join(androidDir, 'app/build.gradle');
let gradle = fs.readFileSync(gradlePath, 'utf8');
if (hasKeystore) {
  fs.copyFileSync(keystoreSrc, keystoreDest);
  if (!gradle.includes('signingConfigs')) {
    gradle = gradle.replace(
      '    buildTypes {',
      `    signingConfigs {
        release {
            storeFile file("minbar-release.jks")
            storePassword System.getenv("KEYSTORE_PASSWORD")
            keyAlias System.getenv("KEY_ALIAS") ?: "minbar"
            keyPassword System.getenv("KEYSTORE_PASSWORD")
        }
    }
    buildTypes {`
    );
  }
  gradle = gradle.replace(
    /buildTypes \{\s*release \{[\s\S]*?\n        \}/,
    `buildTypes {
        release {
            signingConfig signingConfigs.release
            minifyEnabled true
            shrinkResources true
            proguardFiles getDefaultProguardFile('proguard-android.txt'), 'proguard-rules.pro'
        }`
  );
  fs.writeFileSync(gradlePath, gradle);
  fs.writeFileSync(path.join(androidDir, '.build-variant'), 'release\n');
  console.log('patched app/build.gradle (signed + minified release) -> variant=release');
} else {
  // no keystore yet: still strip the debug build's weight where we can
  fs.writeFileSync(path.join(androidDir, '.build-variant'), 'debug\n');
  console.log('no keystore found -> variant=debug');
}

console.log('android shell patch OK');
