package cn.huangzhenyang.orbit;

import android.app.PendingIntent;
import android.appwidget.*;
import android.content.*;
import android.graphics.*;
import android.widget.RemoteViews;
import java.util.*;

public class Month extends AppWidgetProvider {
  static final String NAV = "cn.huangzhenyang.orbit.month.";

  static int ym(Calendar d) {
    return d.get(Calendar.YEAR) * 12 + d.get(Calendar.MONTH);
  }

  public void onReceive(Context c, Intent i) {
    String act = i.getAction();
    if (act != null && act.startsWith(NAV)) {
      int id = i.getIntExtra("id", -1), step = i.getIntExtra("step", 0);
      int now = ym(Calendar.getInstance()),
          dest = step == 0 ? now : Orbit.pref(c).getInt("view" + id, now) + step;
      Orbit.pref(c).edit().putInt("view" + id, dest).apply();
      onUpdate(c, AppWidgetManager.getInstance(c), new int[] {id});
    } else if (Intent.ACTION_DATE_CHANGED.equals(act)
        || Intent.ACTION_TIMEZONE_CHANGED.equals(act)) {
      onUpdate(c, AppWidgetManager.getInstance(c), Orbit.ids(c, Month.class));
    } else super.onReceive(c, i);
  }

  static String lunar(Calendar d) {
    try {
      Class<?> type = Class.forName("android.icu.util.ChineseCalendar");
      Object obj = type.newInstance();
      type.getMethod("setTimeInMillis", long.class).invoke(obj, d.getTimeInMillis());
      int day = (Integer) type.getMethod("get", int.class).invoke(obj, 5);
      int month = (Integer) type.getMethod("get", int.class).invoke(obj, 2);
      if (day == 1) return "正二三四五六七八九十冬腊".charAt(month) + "月";
      if (day == 10) return "初十";
      if (day == 20) return "二十";
      if (day == 30) return "三十";
      return new String[] {"初", "十", "廿"}[day / 10] + "〇一二三四五六七八九".charAt(day % 10);
    } catch (Exception e) {
      return "";
    }
  }

  public void onUpdate(Context c, AppWidgetManager manager, int[] list) {
    Calendar now = Calendar.getInstance();
    for (int id : list) {
      int cur = ym(now), target = Orbit.pref(c).getInt("view" + id, cur);
      Calendar cal = (Calendar) now.clone();
      cal.set(Calendar.DAY_OF_MONTH, 1);
      cal.add(Calendar.MONTH, target - cur);
      int offset = cal.get(Calendar.DAY_OF_WEEK) - 1,
          days = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
      int rows = Math.max(5, (offset + days + 6) / 7);
      Bitmap b = Bitmap.createBitmap(770, 704, Bitmap.Config.ARGB_8888);
      Canvas g = new Canvas(b);
      int white = Color.WHITE, ice = 0xffbfe1ff;
      Orbit.text(g, (target / 12) + " 年  " + (1 + target % 12) + " 月", 385, 73, 55, white);
      Orbit.text(g, "‹", 68, 77, 76, ice);
      Orbit.text(g, "›", 702, 77, 76, ice);
      for (int col = 0; col < 7; col++)
        Orbit.text(
            g,
            "日一二三四五六".substring(col, col + 1),
            55 + 110 * col,
            151,
            35,
            col == 0 || col == 6 ? ice : white);
      Paint p = Orbit.pen();
      p.setColor(0xffb9deff);
      for (int n = 1; n <= days; n++) {
        int pos = offset + n - 1,
            col = pos % 7,
            x = 55 + col * 110,
            y = 217 + pos / 7 * (528 / rows);
        boolean today = cur == target && n == now.get(Calendar.DAY_OF_MONTH);
        if (today) {
          g.drawCircle(x, y - 16, 32, p);
          Paint ink = new Paint(Paint.ANTI_ALIAS_FLAG);
          ink.setTextAlign(Paint.Align.CENTER);
          ink.setTextSize(39);
          ink.setTypeface(Typeface.DEFAULT_BOLD);
          ink.setColor(0xff0d204a);
          g.drawText("" + n, x, y - 2, ink);
        } else Orbit.text(g, "" + n, x, y, 43, col == 0 || col == 6 ? ice : white);
        Orbit.text(g, lunar(cal), x, y + 41, 28, 0xffe7edff);
        cal.add(Calendar.DATE, 1);
      }
      RemoteViews r = new RemoteViews(c.getPackageName(), R.layout.month);
      r.setImageViewBitmap(R.id.grid, b);
      int[] btn = {R.id.back, R.id.today, R.id.ahead};
      for (int j = 0; j < 3; j++) {
        Intent a =
            new Intent(c, Month.class)
                .setAction(NAV + id + "." + j)
                .putExtra("id", id)
                .putExtra("step", j - 1);
        r.setOnClickPendingIntent(btn[j], PendingIntent.getBroadcast(c, id * 3 + j, a, Orbit.F));
      }
      Intent open = c.getPackageManager().getLaunchIntentForPackage("com.android.calendar");
      if (open != null)
        r.setOnClickPendingIntent(R.id.launch, PendingIntent.getActivity(c, id, open, Orbit.F));
      manager.updateAppWidget(id, r);
    }
  }
}
