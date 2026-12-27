package cn.huangzhenyang.orbit;

import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.location.*;
import android.os.*;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

public class Orbit extends AppWidgetProvider {
  static final int W = 0xffffffff,
      B = 0xffa8edff,
      Y = 0xffffd393,
      F = PendingIntent.FLAG_UPDATE_CURRENT | 0x04000000;

  static SharedPreferences pref(Context c) {
    return c.getSharedPreferences("weather", 0);
  }

  static Paint pen() {
    Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    p.setShadowLayer(10, 0, 3, 0xee08111f);
    p.setStrokeCap(Paint.Cap.ROUND);
    return p;
  }

  static void text(Canvas g, String t, int x, int y, int size, int color) {
    Paint p = pen();
    p.setTypeface(Typeface.create("sans-serif-medium", 0));
    p.setTextAlign(Paint.Align.CENTER);
    p.setColor(color);
    p.setTextSize(size);
    g.drawText(t, x, y, p);
  }

  static String hh() {
    return new SimpleDateFormat("HH:mm", Locale.CHINA).format(new Date());
  }

  static int[] ids(Context c, Class<?> cl) {
    return AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, cl));
  }

  public static class Info extends AppWidgetProvider {
    public void onReceive(Context c, Intent it) {
      super.onReceive(c, it);
      if ("orbit.info".equals(it.getAction()))
        onUpdate(c, AppWidgetManager.getInstance(c), ids(c, Info.class));
    }

    public void onUpdate(Context c, AppWidgetManager m, int[] list) {
      if (list.length == 0) return;
      Intent it = c.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
      int pct =
          it == null
              ? -1
              : Math.round(
                  100f * it.getIntExtra("level", 0) / Math.max(1, it.getIntExtra("scale", 100)));
      int tmp = it == null ? -1 : it.getIntExtra("temperature", -1);
      Bitmap b = Bitmap.createBitmap(720, 177, Bitmap.Config.ARGB_8888);
      Canvas g = new Canvas(b);
      String[] val = {
        pct < 0 ? "—" : pct + "%",
        tmp < 0 ? "—" : String.format(Locale.US, "%.1f°", tmp / 10f),
        String.format(Locale.US, "%.0f GB", Environment.getDataDirectory().getUsableSpace() / 1e9)
      };
      String[] labels = {"电量", "电池温度", "可用空间"};
      for (int j = 0; j < 3; j++) {
        text(g, val[j], 115 + j * 235, 88, 61, W);
        text(g, labels[j], 115 + j * 235, 141, 36, j == 1 ? Y : B);
      }
      RemoteViews r = new RemoteViews(c.getPackageName(), R.layout.info);
      r.setImageViewBitmap(R.id.refresh, b);
      r.setOnClickPendingIntent(
          R.id.refresh,
          PendingIntent.getBroadcast(c, 12, new Intent(c, Info.class).setAction("orbit.info"), F));
      m.updateAppWidget(list, r);
    }
  }

  static String condition(int k) {
    return k == 0
        ? "晴"
        : k <= 2
            ? "多云"
            : k == 3
                ? "阴"
                : k <= 48
                    ? "雾"
                    : k < 60
                        ? "小雨"
                        : k <= 67 ? "雨" : k <= 77 ? "雪" : k <= 82 ? "阵雨" : k <= 86 ? "阵雪" : "雷雨";
  }

  static void icon(Canvas g, int x, int y, float size, int code, boolean night) {
    g.save();
    g.translate(x, y);
    g.scale(size, size);
    Paint p = pen();
    p.setShadowLayer(6, 0, 3, 0x90021123);
    if (code < 3) {
      g.save();
      if (code > 0) {
        g.translate(14, -12);
        g.scale(.76f, .76f);
      }
      if (night) {
        Path moon = new Path();
        moon.moveTo(8, -37);
        moon.cubicTo(-51, -31, -38, 48, 13, 32);
        moon.quadTo(32, 26, 35, 6);
        moon.cubicTo(6, 19, -12, -14, 8, -37);
        p.setColor(0xffffe4ac);
        g.drawPath(moon, p);
        p.setColor(W);
        for (int j = 0; j < 2; j++) {
          g.save();
          g.translate(19 + j * 18, -21 - j * 14);
          g.scale(j == 0 ? 1 : .56f, j == 0 ? 1 : .56f);
          Path s = new Path();
          s.moveTo(0, -11);
          s.lineTo(3, -3);
          s.lineTo(10, 0);
          s.lineTo(3, 3);
          s.lineTo(0, 11);
          s.lineTo(-3, 3);
          s.lineTo(-10, 0);
          s.lineTo(-3, -3);
          s.close();
          g.drawPath(s, p);
          g.restore();
        }
      } else {
        p.setColor(Y);
        p.setStrokeWidth(5);
        for (int j = 0; j < 8; j++) {
          g.drawLine(0, 31, 0, 39, p);
          g.rotate(45);
        }
        g.drawCircle(0, 0, 23, p);
      }
      g.restore();
    }
    if (code > 0) {
      g.translate(0, code < 3 ? 11 : -6);
      Path cl = new Path();
      cl.moveTo(-22, 19);
      cl.cubicTo(-45, 19, -44, -12, -22, -13);
      cl.cubicTo(-15, -40, 17, -37, 22, -15);
      cl.cubicTo(45, -14, 46, 19, 22, 19);
      cl.close();
      p.setShader(new LinearGradient(0, -23, 0, 21, W, 0xffabdcff, Shader.TileMode.CLAMP));
      g.drawPath(cl, p);
      p.setShader(null);
      p.setColor(B);
      p.setStrokeWidth(5);
      if (code >= 45 && code <= 48) {
        g.drawLine(-29, 29, 29, 29, p);
        g.drawLine(-14, 39, 19, 39, p);
      }
      if (code >= 50)
        for (int j = -1; j <= 1; j++) {
          if (code >= 71 && code <= 77 || code == 85 || code == 86) g.drawCircle(j * 19, 32, 4, p);
          else g.drawLine(j * 19, 26, j * 19 - 5, 37, p);
        }
    }
    g.restore();
  }

  static String deg(double d) {
    return Math.round(d) + "°";
  }

  static void show(Context c, String hint) {
    int[] list = ids(c, Orbit.class);
    if (list.length == 0) return;
    SharedPreferences s = pref(c);
    Bitmap b = Bitmap.createBitmap(1000, 536, Bitmap.Config.ARGB_8888);
    Canvas g = new Canvas(b);
    Paint shade = new Paint();
    shade.setShader(new RadialGradient(0, 0, 1, 0x65081933, 0x00081933, Shader.TileMode.CLAMP));
    g.save();
    g.translate(500, 272);
    g.scale(645, 341);
    g.drawCircle(0, 0, 1, shade);
    g.restore();
    try {
      JSONObject data = new JSONObject(s.getString("json", "")),
          cur = data.getJSONObject("current"),
          day = data.getJSONObject("daily");
      int k = cur.getInt("weather_code");
      boolean old = System.currentTimeMillis() - s.getLong("time", 0) > 3 * 3600000L;
      icon(g, 137, 137, 2.06f, k, cur.getInt("is_day") == 0);
      text(g, deg(cur.getDouble("temperature_2m")), 389, 186, 140, W);
      text(g, s.getString("place", "南岗区") + "  ·  " + condition(k), 748, 118, 46, W);
      text(
          g,
          deg(day.getJSONArray("temperature_2m_min").getDouble(0))
              + "  /  "
              + deg(day.getJSONArray("temperature_2m_max").getDouble(0)),
          746,
          184,
          45,
          B);
      for (int j = 1; j < 4; j++) {
        int x = 155 + 345 * (j - 1);
        String stamp = day.getJSONArray("time").getString(j);
        Date dt = new SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).parse(stamp);
        text(g, new SimpleDateFormat("M/d  E", Locale.CHINA).format(dt), x, 306, 37, W);
        icon(g, x - 107, 379, .84f, day.getJSONArray("weather_code").getInt(j), false);
        text(
            g,
            deg(day.getJSONArray("temperature_2m_min").getDouble(j))
                + " / "
                + deg(day.getJSONArray("temperature_2m_max").getDouble(j)),
            x + 42,
            395,
            38,
            W);
      }
      String state = hint != null ? hint : (old ? "缓存  " : "") + s.getString("stamp", "") + "  更新";
      text(g, state + "    ·    Open-Meteo", 500, 506, 30, W);
    } catch (Exception e) {
      text(g, hint == null ? "点按获取本地天气" : hint, 500, 275, 45, W);
    }
    RemoteViews r = new RemoteViews(c.getPackageName(), R.layout.orbit);
    r.setImageViewBitmap(R.id.refresh, b);
    r.setOnClickPendingIntent(
        R.id.refresh,
        PendingIntent.getActivity(
            c,
            4,
            new Intent(c, Locate.class)
                .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_NO_ANIMATION
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP),
            F));
    AppWidgetManager.getInstance(c).updateAppWidget(list, r);
  }

  static synchronized void load(Context c, Location loc) {
    SharedPreferences s = pref(c);
    String la = s.getString("la", "45.75"),
        lo = s.getString("lo", "126.65"),
        name = s.getString("place", "南岗区");
    if (loc != null) {
      la = String.format(Locale.US, "%.2f", loc.getLatitude());
      lo = String.format(Locale.US, "%.2f", loc.getLongitude());
      if (!la.equals(s.getString("la", ""))
          || !lo.equals(s.getString("lo", ""))
          || !s.getBoolean("resolved", false)) {
        name = "当前位置";
        try {
          List<Address> ad =
              new Geocoder(c, Locale.CHINA)
                  .getFromLocation(Double.parseDouble(la), Double.parseDouble(lo), 1);
          if (ad != null && !ad.isEmpty()) {
            String n = ad.get(0).getSubLocality();
            if (n == null) n = ad.get(0).getLocality();
            if (n != null && n.length() <= 7) name = n;
          }
        } catch (Exception ignored) {
        }
        if (name.equals("当前位置")
            && Math.abs(loc.getLatitude() - 45.75) < .035
            && Math.abs(loc.getLongitude() - 126.65) < .045) name = "南岗区";
      }
    }
    HttpURLConnection h = null;
    try {
      h =
          (HttpURLConnection)
              new URL(
                      "https://api.open-meteo.com/v1/forecast?latitude="
                          + la
                          + "&longitude="
                          + lo
                          + "&current=temperature_2m,weather_code,is_day&daily=temperature_2m_max,temperature_2m_min,weather_code&timezone=auto&forecast_days=4")
                  .openConnection();
      h.setConnectTimeout(3600);
      h.setReadTimeout(3800);
      StringBuilder sb = new StringBuilder();
      try (BufferedReader in =
          new BufferedReader(new InputStreamReader(h.getInputStream(), "UTF-8"))) {
        String line;
        while ((line = in.readLine()) != null) sb.append(line);
      }
      JSONObject d = new JSONObject(sb.toString());
      d.getJSONObject("current").getInt("weather_code");
      d.getJSONObject("daily").getJSONArray("time").getString(3);
      s.edit()
          .putString("json", sb.toString())
          .putString("place", name)
          .putString("la", la)
          .putString("lo", lo)
          .putBoolean(
              "resolved", loc == null ? s.getBoolean("resolved", false) : !name.equals("当前位置"))
          .putLong("time", System.currentTimeMillis())
          .putString("stamp", hh())
          .apply();
      show(c, null);
    } catch (Exception ex) {
      android.util.Log.w("OrbitSky", ex.getClass().getSimpleName());
      show(c, s.contains("json") ? "缓存 " + s.getString("stamp", "") : "点按重试");
    } finally {
      if (h != null) h.disconnect();
    }
  }

  static final String MANUAL = "cn.huangzhenyang.orbit.REFRESH";
  static final java.util.concurrent.atomic.AtomicBoolean busy =
      new java.util.concurrent.atomic.AtomicBoolean();

  public void onReceive(Context c, Intent i) {
    if (MANUAL.equals(i.getAction())) refresh(c, (Location) i.getParcelableExtra("position"), true);
    else super.onReceive(c, i);
  }

  public void onUpdate(Context c, AppWidgetManager m, int[] l) {
    refresh(c, null, false);
  }

  void refresh(Context context, final Location position, final boolean manual) {
    if (!busy.compareAndSet(false, true)) return;
    final Context c = context.getApplicationContext();
    final PendingResult token = goAsync();
    new Thread(
            () -> {
              try {
                android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
                long age = System.currentTimeMillis() - pref(c).getLong("time", 0);
                if (!manual && age >= 0 && age < 1200000 && pref(c).contains("json")) show(c, null);
                else load(c, position);
              } finally {
                busy.set(false);
                if (token != null) token.finish();
              }
            },
            "OrbitRefresh")
        .start();
  }

  public static class Locate extends Activity implements LocationListener {
    boolean done;
    LocationManager lm;
    Handler handler = new Handler();

    public void onCreate(Bundle b) {
      super.onCreate(b);
      getWindow()
          .addFlags(
              android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                  | android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
      getWindow().setWindowAnimations(0);
      if (busy.get()) {
        finish();
        return;
      }
      if (checkCallingOrSelfPermission("android.permission.ACCESS_COARSE_LOCATION") != 0) {
        try {
          Activity.class
              .getMethod("requestPermissions", String[].class, int.class)
              .invoke(this, new String[] {"android.permission.ACCESS_COARSE_LOCATION"}, 45);
        } catch (Exception e) {
          finishWith(null);
        }
      } else begin();
    }

    public void onRequestPermissionsResult(int code, String[] perm, int[] res) {
      if (res.length > 0 && res[0] == 0) begin();
      else finishWith(null);
    }

    void begin() {
      try {
        lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        Location l = lm.getLastKnownLocation("network");
        if (l != null && Math.abs(System.currentTimeMillis() - l.getTime()) < 900000) {
          finishWith(l);
          return;
        }
        lm.requestSingleUpdate("network", this, Looper.getMainLooper());
        handler.postDelayed(() -> finishWith(null), 3000);
      } catch (Exception e) {
        finishWith(null);
      }
    }

    public void onLocationChanged(Location l) {
      finishWith(l);
    }

    public void onProviderEnabled(String p) {}

    public void onProviderDisabled(String p) {}

    public void onStatusChanged(String p, int s, Bundle b) {}

    void finishWith(final Location l) {
      if (done) return;
      done = true;
      handler.removeCallbacksAndMessages(null);
      if (lm != null)
        try {
          lm.removeUpdates(this);
        } catch (Exception ignored) {
        }
      if (l == null) Toast.makeText(this, "未取得定位，沿用上次地区", Toast.LENGTH_SHORT).show();
      Intent refresh = new Intent(this, Orbit.class).setAction(MANUAL);
      if (l != null) refresh.putExtra("position", l);
      sendBroadcast(refresh);
      finish();
      overridePendingTransition(0, 0);
    }

    protected void onDestroy() {
      handler.removeCallbacksAndMessages(null);
      if (!done && lm != null)
        try {
          lm.removeUpdates(this);
        } catch (Exception ignored) {
        }
      super.onDestroy();
    }
  }
}
