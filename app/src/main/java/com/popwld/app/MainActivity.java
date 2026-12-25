package com.popwld.app;
import android.app.*; import android.app.job.*; import android.content.*; import android.net.Uri; import android.os.*; import android.webkit.*;

public class MainActivity extends Activity {
  WebView web;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    web = new WebView(this);
    setContentView(web);
    web.getSettings().setJavaScriptEnabled(true);
    web.getSettings().setDomStorageEnabled(true);
    web.addJavascriptInterface(this, "App");
    web.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        if (!r.isForMainFrame()) return false;
        try { startActivity(new Intent(Intent.ACTION_VIEW, r.getUrl())); } catch (Exception e) {}
        return true;
      }
    });
    try (java.io.InputStream in = getAssets().open("index.html")) {
      java.util.Scanner s = new java.util.Scanner(in, "UTF-8").useDelimiter("\\A");
      web.loadDataWithBaseURL("https://popwld.com/", s.next(), "text/html", "UTF-8", null);
    } catch (Exception e) {}
    if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
    ((JobScheduler) getSystemService(JOB_SCHEDULER_SERVICE)).schedule(
      new JobInfo.Builder(1, new ComponentName(this, NewsJob.class))
        .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPeriodic(15 * 60 * 1000).build());
  }
  @JavascriptInterface public void share(String text) {
    startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), "Share"));
  }
  @Override public void onBackPressed() {
    web.evaluateJavascript("back()", r -> { if (!"true".equals(r)) finish(); });
  }
}
