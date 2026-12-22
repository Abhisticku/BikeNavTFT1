package com.bikenav.tft;
import android.app.Activity;
import android.content.*;
import android.os.Bundle;
import android.widget.*;

public class MainActivity extends Activity {
    public void onCreate(Bundle b) {
        super.onCreate(b);
        SharedPreferences p = getSharedPreferences("nav", 0);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(40, 80, 40, 40);
        EditText key = field(l, "Mappls key", p.getString("key", ""));
        EditText dest = field(l, "Destination: lat,lng", p.getString("dest", ""));
        Button start = new Button(this), stop = new Button(this);
        start.setText("START"); stop.setText("STOP");
        Button pick = new Button(this);
        pick.setText("PICK ON MAP");
        pick.setOnClickListener(v -> {
            p.edit().putString("key", key.getText().toString().trim()).apply();
            startActivity(new Intent(this, MapActivity.class));
        });
        this.dest = dest;
        l.addView(pick); l.addView(start); l.addView(stop);
        setContentView(l);
        requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION",
                "android.permission.ACCESS_COARSE_LOCATION", "android.permission.POST_NOTIFICATIONS"}, 1);
        start.setOnClickListener(v -> {
            if (checkSelfPermission("android.permission.ACCESS_FINE_LOCATION") != 0) {
                Toast.makeText(this, "Allow precise location", Toast.LENGTH_LONG).show();
                return;
            }
            p.edit().putString("key", key.getText().toString().trim())
                    .putString("dest", dest.getText().toString().replace(" ", "")).apply();
            stopService(new Intent(this, NavService.class));
            startForegroundService(new Intent(this, NavService.class));
        });
        stop.setOnClickListener(v -> stopService(new Intent(this, NavService.class)));
    }
    EditText dest;
    protected void onResume() {
        super.onResume();
        dest.setText(getSharedPreferences("nav", 0).getString("dest", ""));
    }
    EditText field(LinearLayout l, String hint, String text) {
        EditText e = new EditText(this);
        e.setHint(hint); e.setText(text); e.setSingleLine();
        l.addView(e);
        return e;
    }
}
