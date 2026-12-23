package com.caeli.gps;
import android.app.*; import android.os.*; import android.location.*; import android.widget.*; import android.content.*; import android.provider.Settings; import android.graphics.Color;
public class MainActivity extends Activity {
 EditText lat,lon,name; TextView status; LocationManager lm; Handler h=new Handler(); boolean running; double a,b;
 String[] providers={"gps","network"};
 Runnable tick=new Runnable(){public void run(){if(!running)return; try{for(String p:providers){Location l=new Location(p); l.setLatitude(a);l.setLongitude(b);l.setAccuracy(5);l.setAltitude(0);l.setTime(System.currentTimeMillis());l.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());lm.setTestProviderLocation(p,l);}h.postDelayed(this,1000);}catch(Exception e){stop();status.setText(e.toString());}}};
 public void onCreate(Bundle s){super.onCreate(s);lm=(LocationManager)getSystemService(LOCATION_SERVICE); LinearLayout v=new LinearLayout(this);v.setOrientation(1);v.setPadding(32,48,32,32);v.setBackgroundColor(0xff151923);ScrollView scroll=new ScrollView(this);scroll.addView(v);setContentView(scroll);
 status=new TextView(this);status.setText("Caeli GPS • Ready");status.setTextSize(24);status.setTextColor(Color.WHITE);v.addView(status);
 lat=field(v,"Latitude");lon=field(v,"Longitude");name=field(v,"Favorite name");lat.setText("40.7128");lon.setText("-74.0060");
 button(v,"Developer settings",()->startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)));
 button(v,"Start mock location",()->startMock());button(v,"Stop mock location",()->stop());
 button(v,"Save favorite",()->{try{validate();String n=name.getText().toString().trim();if(n.isEmpty())throw new Exception("Enter a favorite name");getPreferences(0).edit().putString(n,a+","+b).apply();status.setText("Saved "+n);}catch(Exception e){status.setText(e.getMessage());}});
 button(v,"Load favorite",()->{String[] keys=getPreferences(0).getAll().keySet().toArray(new String[0]);java.util.Arrays.sort(keys);new AlertDialog.Builder(this).setTitle("Favorites").setItems(keys,(d,i)->{String[] xy=getPreferences(0).getString(keys[i],"0,0").split(",");lat.setText(xy[0]);lon.setText(xy[1]);name.setText(keys[i]);}).show();});
 }
 EditText field(LinearLayout v,String hint){EditText e=new EditText(this);e.setSingleLine();e.setHint(hint);v.addView(e);return e;}
 void button(LinearLayout v,String label,Runnable r){Button x=new Button(this);x.setText(label);x.setOnClickListener(w->r.run());v.addView(x);}
 void validate() throws Exception{a=Double.parseDouble(lat.getText().toString());b=Double.parseDouble(lon.getText().toString());if(!Double.isFinite(a)||!Double.isFinite(b)||Math.abs(a)>90||Math.abs(b)>180)throw new Exception("Invalid coordinates");}
 void startMock(){stop();try{validate();for(String p:providers){lm.addTestProvider(p,false,false,false,false,true,true,true,1,1);lm.setTestProviderEnabled(p,true);}running=true;status.setText("Mock location active: "+a+", "+b);tick.run();}catch(Exception e){stop();status.setText("Select Caeli GPS as mock location app. "+e.getMessage());}}
 void stop(){running=false;h.removeCallbacks(tick);for(String p:providers){try{lm.removeTestProvider(p);}catch(Exception ignored){}}status.setText("Mock location stopped");}
 protected void onDestroy(){stop();super.onDestroy();}
}
