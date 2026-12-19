package com.stockglance.app;
import android.app.*;import android.appwidget.*;import android.content.*;import android.widget.*;import java.util.*;
public class StockWidget extends AppWidgetProvider {
 static final String REFRESH="com.stockglance.app.REFRESH";
 static void renderAll(Context c){AppWidgetManager m=AppWidgetManager.getInstance(c);for(int id:m.getAppWidgetIds(new ComponentName(c,StockWidget.class))){RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.widget);StringBuilder b=new StringBuilder();int n=0;for(String s:Quotes.symbols(c)){if(n++==3)break;b.append(s).append("  ").append(Quotes.cached(c,s)).append("\n");}v.setTextViewText(R.id.quotes,b.length()==0?"Open app to add stocks":b.toString());v.setOnClickPendingIntent(R.id.title,PendingIntent.getActivity(c,0,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));v.setOnClickPendingIntent(R.id.refresh,PendingIntent.getBroadcast(c,0,new Intent(c,StockWidget.class).setAction(REFRESH),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));m.updateAppWidget(id,v);}}
 @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids){renderAll(c);refresh(c);}
 @Override public void onReceive(Context c,Intent i){super.onReceive(c,i);if(REFRESH.equals(i.getAction()))refresh(c);}
 void refresh(Context c){PendingResult p=goAsync();new Thread(()->{try{int n=0;for(String s:Quotes.symbols(c)){if(n++==3)break;String q=Quotes.quote(c,s);Quotes.prefs(c).edit().putString("q:"+s,q).apply();}renderAll(c);}finally{p.finish();}}).start();}
}
