package com.bikenav.tft;
import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.*;
import android.location.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import java.net.*;

public class MapActivity extends Activity {
    double lat = 23.84, lon = 91.63;
    int zoom = 15, request;
    String key;
    Bitmap map;
    View view;
    TextView info;
    float downX, downY, dx, dy;

    public void onCreate(Bundle b) {
        super.onCreate(b);
        SharedPreferences p = getSharedPreferences("nav", 0);
        Net.start(this);
        key = p.getString("key", "");
        try {
            LocationManager lm = getSystemService(LocationManager.class);
            Location l = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (l == null) l = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (l != null) { lat = l.getLatitude(); lon = l.getLongitude(); }
        } catch (Exception e) {}
        Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
        view = new View(this) {
            protected void onDraw(Canvas c) {
                int w = getWidth(), h = getHeight();
                float x = w / 2f, y = h / 2f;
                if (map != null) c.drawBitmap(map, null, new RectF(dx, y - x + dy, w + dx, y + x + dy), paint);
                paint.setColor(Color.RED); paint.setStrokeWidth(6);
                c.drawLine(x - 40, y, x + 40, y, paint);
                c.drawLine(x, y - 40, x, y + 40, paint);
            }
        };
        view.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) { downX = e.getX(); downY = e.getY(); }
            else {
                dx = e.getX() - downX; dy = e.getY() - downY;
                if (e.getAction() == MotionEvent.ACTION_UP) {
                    double m = 1.09 * Math.pow(2, 16 - zoom) * 400 / v.getWidth();
                    lon -= dx * m / (111320 * Math.cos(Math.toRadians(lat)));
                    lat += dy * m / 110540;
                    load();
                }
                v.invalidate();
            }
            return true;
        });
        LinearLayout root = new LinearLayout(this), bar = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        info = new TextView(this);
        root.addView(info);
        root.addView(view, new LinearLayout.LayoutParams(-1, 0, 1));
        button(bar, "ZOOM +", () -> { if (zoom < 18) zoom++; load(); });
        button(bar, "ZOOM -", () -> { if (zoom > 8) zoom--; load(); });
        button(bar, "USE THIS", () -> {
            p.edit().putString("dest", lat + "," + lon).apply();
            finish();
        });
        root.addView(bar);
        setContentView(root);
        load();
    }
    void button(LinearLayout bar, String text, Runnable r) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(v -> r.run());
        bar.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
    }
    void load() {
        int id = ++request;
        double a = lat, o = lon;
        int z = zoom;
        info.setText("Loading map...");
        new Thread(() -> {
            Bitmap m = null;
            String why = "bad picture";
            try {
                HttpURLConnection c = Net.open("https://tile.mappls.com/map/raster_tile/still_image?center="
                        + a + "," + o + "&zoom=" + z + "&size=400x400&ssf=1&access_token=" + key);
                c.setConnectTimeout(8000); c.setReadTimeout(8000);
                if (c.getResponseCode() != 200) why = "HTTP " + c.getResponseCode();
                m = BitmapFactory.decodeStream(c.getInputStream());
            } catch (Exception e) { if (why.equals("bad picture")) why = e.getClass().getSimpleName(); }
            Bitmap got = m;
            String error = why;
            runOnUiThread(() -> {
                if (id != request) return;
                if (got != null) { map = got; dx = 0; dy = 0; }
                info.setText(got != null ? "Drag the map. Put the red cross on your destination." : "Map failed: " + error);
                view.invalidate();
            });
        }).start();
    }
}
