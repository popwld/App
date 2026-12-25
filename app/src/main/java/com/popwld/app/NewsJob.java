package com.popwld.app;
import android.app.*; import android.app.job.*; import android.content.*; import android.os.Build; import android.text.Html;
import org.json.*;

public class NewsJob extends JobService {
  @Override public boolean onStartJob(JobParameters p) {
    new Thread(() -> {
      try (java.io.InputStream in = new java.net.URL("https://popwld.com/wp-json/wp/v2/posts?per_page=1&_fields=id,title").openStream()) {
        JSONObject post = new JSONArray(new java.util.Scanner(in, "UTF-8").useDelimiter("\\A").next()).getJSONObject(0);
        SharedPreferences sp = getSharedPreferences("news", 0);
        int id = post.getInt("id"), last = sp.getInt("id", 0);
        sp.edit().putInt("id", id).apply();
        if (last != 0 && id != last) notifyUser(Html.fromHtml(post.getJSONObject("title").getString("rendered"), 0).toString());
      } catch (Exception e) {}
      jobFinished(p, false);
    }).start();
    return true;
  }
  void notifyUser(String title) {
    NotificationManager nm = getSystemService(NotificationManager.class);
    Notification.Builder b;
    if (Build.VERSION.SDK_INT >= 26) {
      nm.createNotificationChannel(new NotificationChannel("news", "Breaking News", NotificationManager.IMPORTANCE_HIGH));
      b = new Notification.Builder(this, "news");
    } else b = new Notification.Builder(this);
    nm.notify(1, b.setSmallIcon(R.drawable.icon).setContentTitle("Breaking News").setContentText(title).setAutoCancel(true)
      .setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE)).build());
  }
  @Override public boolean onStopJob(JobParameters p) { return true; }
}
