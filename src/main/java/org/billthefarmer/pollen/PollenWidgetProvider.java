////////////////////////////////////////////////////////////////////////////////
//
//  Pollen UK - Android pollen forecast
//
//  Copyright (C) 2021	Bill Farmer
//
//  This program is free software; you can redistribute it and/or modify
//  it under the terms of the GNU General Public License as published by
//  the Free Software Foundation; either version 3 of the License, or
//  (at your option) any later version.
//
//  This program is distributed in the hope that it will be useful,
//  but WITHOUT ANY WARRANTY; without even the implied warranty of
//  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
//  GNU General Public License for more details.
//
//  You should have received a copy of the GNU General Public License
//  along with this program.  If not, see <http://www.gnu.org/licenses/>.
//
//  Bill Farmer	 william j farmer [at] yahoo [dot] co [dot] uk.
//
///////////////////////////////////////////////////////////////////////////////

package org.billthefarmer.pollen;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;

// PollenWidgetProvider
@SuppressWarnings("deprecation")
public class PollenWidgetProvider extends AppWidgetProvider
{
    public static final String TAG = "PollenWidgetProvider";
    public static final String TITLE_TEMPLATE = "%s  %s";

    // onReceive
    @Override
    public void onReceive(Context context, Intent intent)
    {
        if (BuildConfig.DEBUG)
            Log.d(TAG, "onReceive " + intent);

        super.onReceive(context, intent);
    }

    // onAppWidgetOptionsChanged
    @Override
    public void onAppWidgetOptionsChanged(Context context,
                                          AppWidgetManager appWidgetManager,
                                          int appWidgetId,
                                          Bundle newOptions)
    {
        // Update widget, ignore options
        int[] appWidgetIds = {appWidgetId};
        onUpdate(context, appWidgetManager, appWidgetIds);
    }

    // onUpdate
    @Override
    public void onUpdate(Context context,
                         AppWidgetManager appWidgetManager,
                         int[] appWidgetIds)
    {
        // Get preferences
        SharedPreferences preferences =
            PreferenceManager.getDefaultSharedPreferences(context);
        String text =
            preferences.getString(Pollen.PREF_TEXT, "");
        String icons =
            preferences.getString(Pollen.PREF_ICONS, "");

        DateFormat format = DateFormat.getDateTimeInstance();
        String title = String.format(Locale.getDefault(), TITLE_TEMPLATE,
                                     context.getString(R.string.appName),
                                     format.format(new Date()));

        // Create an Intent to launch Pollen
        Intent intent = new Intent(context, Pollen.class);
        //noinspection InlinedApi
        PendingIntent pendingIntent =
            PendingIntent.getActivity(context, 0, intent,
                                      PendingIntent.FLAG_UPDATE_CURRENT |
                                      PendingIntent.FLAG_IMMUTABLE);
        // Create an Intent to update widget
        Intent refresh = new Intent(context, PollenWidgetRefresh.class);
        //noinspection InlinedApi
        PendingIntent refreshIntent =
            PendingIntent.getActivity(context, 0, refresh,
                                      PendingIntent.FLAG_UPDATE_CURRENT |
                                      PendingIntent.FLAG_IMMUTABLE);

        // Get the layout for the widget and attach an on-click
        // listener to the view.
        RemoteViews views = new
            RemoteViews(context.getPackageName(), R.layout.widget);
        views.setOnClickPendingIntent(R.id.widget, pendingIntent);
        views.setOnClickPendingIntent(R.id.refresh, refreshIntent);
        views.setViewVisibility(R.id.refresh, View.VISIBLE);
        views.setViewVisibility(R.id.progress, View.INVISIBLE);
        views.setTextViewText(R.id.title, title);
        views.setTextViewText(R.id.text, text);
        views.setTextViewText(R.id.icons, icons);

        // Tell the AppWidgetManager to perform an update on the app
        // widgets.
        appWidgetManager.updateAppWidget(appWidgetIds, views);
    }
}
