// Android shell patch — runs in CI right after `npx cap add android` / `cap sync`.
//
// 1) Hardware / gesture back button: hand it to the web app first via window.appBack().
//    The web app returns true when it handled the back (go back a screen, close the menu),
//    and false on the home screen — only then do we let Android close the app.
// 2) Kill the white flash: dark #0d2017 window + splash background, and the same colour
//    on the WebView itself before/while it loads.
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

// ---- 1) MainActivity -------------------------------------------------------
const mainActivity = `package ${appId};

import android.graphics.Color;
import android.os.Bundle;
import android.webkit.WebView;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    private static final String BACKGROUND = "${BG}";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WebView webView = currentWebView();
        if (webView != null) {
            webView.setBackgroundColor(Color.parseColor(BACKGROUND));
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
console.log('patched', path.join(pkgDir, 'MainActivity.java'), '(back button -> window.appBack)');

// ---- 2) Colours + themes ---------------------------------------------------
const colorsPath = path.join(resDir, 'values/minbar_colors.xml');
fs.writeFileSync(
  colorsPath,
  `<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="minbar_background">${BG}</color>
</resources>
`
);
console.log('wrote', colorsPath);

const stylesPath = path.join(resDir, 'values/styles.xml');
let styles = fs.readFileSync(stylesPath, 'utf8');

// dark window background for the app theme (no white flash between windows)
styles = styles.replace(
  /<style name="AppTheme\.NoActionBar"[^>]*>([\s\S]*?)<\/style>/,
  (_m, body) =>
    `<style name="AppTheme.NoActionBar" parent="Theme.AppCompat.DayNight.NoActionBar">${body.trimEnd()}\n` +
    `        <item name="android:windowBackground">@color/minbar_background</item>\n    </style>`
);

// the launch (splash) theme: dark background on every Android version
styles = styles.replace('<item name="android:background">@drawable/splash</item>',
  '<item name="android:background">@color/minbar_background</item>');
styles = styles.replace(
  /<style name="AppTheme\.NoActionBarLaunch"[^>]*>([\s\S]*?)<\/style>/,
  (_m, body) =>
    `<style name="AppTheme.NoActionBarLaunch" parent="Theme.SplashScreen">${body.trimEnd()}\n` +
    `        <item name="android:windowBackground">@color/minbar_background</item>\n` +
    `        <item name="android:windowSplashScreenBackground">@color/minbar_background</item>\n` +
    `        <item name="windowSplashScreenBackground">@color/minbar_background</item>\n    </style>`
);

fs.writeFileSync(stylesPath, styles);
console.log('patched', stylesPath, `(window + splash background ${BG})`);

// ---- 3) sanity check -------------------------------------------------------
const check = fs.readFileSync(stylesPath, 'utf8');
if (!check.includes('minbar_background') || !check.includes('windowSplashScreenBackground')) {
  throw new Error('styles.xml patch did not apply — template changed?');
}
console.log('android shell patch OK');
