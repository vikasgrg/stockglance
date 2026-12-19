package com.stockglance.app;
import android.content.*; import org.json.*; import java.net.*; import java.io.*; import java.util.*;
final class Quotes {
 static android.content.SharedPreferences prefs(Context c){return c.getSharedPreferences("stocks",0);}
 static List<String> symbols(Context c){String s=prefs(c).getString("symbols","RELIANCE.NS,HDFCBANK.NS,INFY.NS"); return s.isEmpty()?new ArrayList<>():new ArrayList<>(Arrays.asList(s.split(",")));}
 static void save(Context c,List<String> s){prefs(c).edit().putString("symbols",String.join(",",s)).apply();}
 static String quote(Context c,String s){
 try {
 URL u=new URL("https://query1.finance.yahoo.com/v8/finance/chart/"+URLEncoder.encode(s,"UTF-8")+"?interval=1d&range=1d");
 HttpURLConnection h=(HttpURLConnection)u.openConnection(); h.setConnectTimeout(2500);h.setReadTimeout(2500);h.setRequestProperty("User-Agent","Mozilla/5.0");
 StringBuilder b=new StringBuilder();try(BufferedReader r=new BufferedReader(new InputStreamReader(h.getInputStream()))){String l;while((l=r.readLine())!=null)b.append(l);}finally{h.disconnect();}
 JSONObject m=new JSONObject(b.toString()).getJSONObject("chart").getJSONArray("result").getJSONObject(0).getJSONObject("meta");
 double p=m.getDouble("regularMarketPrice"), prev=m.optDouble("chartPreviousClose",Double.NaN);
 String time=new java.text.SimpleDateFormat("dd MMM HH:mm",Locale.US).format(new Date(m.getLong("regularMarketTime")*1000L));
 String v=String.format(Locale.US,"₹%.2f",p)+(Double.isFinite(prev)&&prev>0?String.format(Locale.US,"  %+.2f (%+.2f%%)",p-prev,(p-prev)*100/prev):"")+"  • "+time;
 prefs(c).edit().putString("q:"+s,v).apply();return v;
 }catch(Exception e){return prefs(c).getString("q:"+s,"Quote unavailable")+" [not refreshed]";}
 }
 static String cached(Context c,String s){return prefs(c).getString("q:"+s,"Not loaded");}
}
