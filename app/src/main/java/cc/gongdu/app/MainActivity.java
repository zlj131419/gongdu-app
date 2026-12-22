package cc.gongdu.app;
import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
public class MainActivity extends Activity {
    private WebView web;
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 1);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient() {
            @Override public void onPermissionRequest(final PermissionRequest req) {
                runOnUiThread(() -> req.grant(req.getResources()));
            }
        });
        setContentView(web);
        web.loadUrl("https://gongdu.bbroot.com/");
        checkUpdate();
    }
    private void checkUpdate() {
        new Thread(() -> {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(
                    "https://gitee.com/api/v5/repos/vhecn/gongdu-release/releases/latest").openConnection();
                c.setConnectTimeout(8000); c.setReadTimeout(8000);
                BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder(); String line;
                while ((line = r.readLine()) != null) sb.append(line);
                JSONObject j = new JSONObject(sb.toString());
                String tag = j.optString("tag_name", "").replace("gongdu-v", "");
                String cur = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
                if (tag.isEmpty() || tag.equals(cur)) return;
                String[] a = tag.split("\\."), b = cur.split("\\.");
                boolean newer = false;
                for (int i = 0; i < Math.max(a.length, b.length); i++) {
                    int x = i < a.length ? Integer.parseInt(a[i]) : 0;
                    int y = i < b.length ? Integer.parseInt(b[i]) : 0;
                    if (x != y) { newer = x > y; break; }
                }
                if (!newer) return;
                String url = "https://gitee.com/vhecn/gongdu-release/releases/download/gongdu-v" + tag + "/gongdu.apk";
                runOnUiThread(() -> new AlertDialog.Builder(this)
                    .setTitle("共读有新版 " + tag)
                    .setMessage("点更新下载安装，数据不丢失。")
                    .setPositiveButton("更新", (d, w) ->
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))))
                    .setNegativeButton("稍后", null).show());
            } catch (Exception ignored) {}
        }).start();
    }
    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
