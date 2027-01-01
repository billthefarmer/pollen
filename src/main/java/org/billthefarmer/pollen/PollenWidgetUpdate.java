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

import android.Manifest;
import android.app.PendingIntent;
import android.app.Service;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.preference.PreferenceManager;
import android.util.JsonReader;
import android.util.JsonToken;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import java.io.InputStreamReader;

import java.net.URL;

import java.util.Locale;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// PollenWidgetUpdate
@SuppressWarnings("deprecation")
public class PollenWidgetUpdate extends Service
{
    public static final String TAG = "PollenWidgetUpdate";

    private Handler handler;
    private ExecutorService executor;

    // onCreate
    @Override
    public void onCreate()
    {
        // Get handler
        handler = new Handler(Looper.getMainLooper());

        // Executor
        executor = Executors.newSingleThreadExecutor();
    }

    // onStartCommand
    @Override
    public int onStartCommand(Intent intent, int flags, int startId)
    {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
            checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
            == PackageManager.PERMISSION_GRANTED)
        {
            LocationManager locationManager = (LocationManager)
                getSystemService(LOCATION_SERVICE);
            String provider =
                locationManager.getBestProvider(new Criteria(), true);
            Location location = locationManager.getLastKnownLocation(provider);
            if (location == null)
                locationManager.requestSingleUpdate(provider,
                                                    new LocationListener()
                {
                    @Override
                    public void onLocationChanged(Location location)
                    {
                        startPollenTask(location);
                    }

                    @Override
                    public void onStatusChanged(String provider, int status,
                                                Bundle extras) {}
                    @Override
                    public void onProviderEnabled(String provider) {}

                    @Override
                    public void onProviderDisabled(String provider) {}
                }, null);

            else
                startPollenTask(location);
        }

        return START_NOT_STICKY;
    }

    // onBind
    @Override
    public IBinder onBind(Intent intent)
    {
        return null;
    }

    // startPollenTask
    private void startPollenTask(Location location)
    {
        pollenFromLocation(location);

        // Get the layout for the widget
        RemoteViews views = new
            RemoteViews(getPackageName(), R.layout.widget);
        views.setViewVisibility(R.id.refresh, View.INVISIBLE);
        views.setViewVisibility(R.id.progress, View.VISIBLE);

        // Get manager
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this);
        ComponentName provider = new
            ComponentName(this, PollenWidgetProvider.class);

        int appWidgetIds[] = appWidgetManager.getAppWidgetIds(provider);
        appWidgetManager.partiallyUpdateAppWidget(appWidgetIds, views);
    }

    // pollenFromLocation
    private void pollenFromLocation(Location location)
    {
        double lat = location.getLatitude();
	double lng = location.getLongitude();

        String url = String.format(Locale.ENGLISH, Pollen.AIR_QUALITY_URL,
                                   lat, lng);

        // Build message
        StringBuilder message = new StringBuilder();

        executor.execute(() ->
        {
            int alderPollen = -1;
            int birchPollen = -1;
            int grassPollen = -1;
            int mugwortPollen = -1;
            int olivePollen = -1;
            int ragweedPollen = -1;

            double uvIndex = 0.0;
            double uvIndexClearSky = 0.0;
            double airQuality = 0.0;

                // Read the json from the url
            try (JsonReader reader = new JsonReader
                 (new InputStreamReader
                  (new URL(url).openStream())))
            {
                reader.beginObject();
                while (reader.hasNext())
                {
                    if (Pollen.CURRENT.equals(reader.nextName()))
                    {
                        reader.beginObject();
                        while (reader.hasNext())
                        {
                            switch (reader.nextName())
                            {
                            case Pollen.ALDER_POLLEN:
                                if (JsonToken.NULL == reader.peek())
                                    reader.skipValue();

                                else
                                    alderPollen = reader.nextInt();
                                break;

                            case Pollen.BIRCH_POLLEN:
                                if (JsonToken.NULL == reader.peek())
                                    reader.skipValue();

                                else
                                    birchPollen = reader.nextInt();
                                break;

                            case Pollen.GRASS_POLLEN:
                                if (JsonToken.NULL == reader.peek())
                                    reader.skipValue();

                                else
                                    grassPollen = reader.nextInt();
                                break;

                            case Pollen.MUGWORT_POLLEN:
                                if (JsonToken.NULL == reader.peek())
                                    reader.skipValue();

                                else
                                    mugwortPollen = reader.nextInt();
                                break;

                            case Pollen.OLIVE_POLLEN:
                                if (JsonToken.NULL == reader.peek())
                                    reader.skipValue();

                                else
                                    olivePollen = reader.nextInt();
                                break;

                            case Pollen.RAGWEED_POLLEN:
                                if (JsonToken.NULL == reader.peek())
                                    reader.skipValue();

                                else
                                    ragweedPollen = reader.nextInt();
                                break;

                            case Pollen.UV_INDEX:
                                uvIndex = reader.nextDouble();
                                break;

                            case Pollen.UV_INDEX_CLEAR_SKY:
                                uvIndexClearSky = reader.nextDouble();
                                break;

                            case Pollen.EUROPEAN_AQI:
                                airQuality = reader.nextDouble();
                                break;

                            default:
                                reader.skipValue();
                                break;
                            }
                        }
                        reader.endObject();
                    }

                    else
                        reader.skipValue();
                }
                reader.endObject();

                String pollen =
                    Pollen.getPollenText(alderPollen + birchPollen +
                                         olivePollen, grassPollen,
                                         mugwortPollen + ragweedPollen);

                String uv = Pollen.getUVText(uvIndex);
                String clearSky = Pollen.getUVText(uvIndexClearSky);
                String air = Pollen.getAirQualityText(airQuality);
                message.append(String.format(Locale.getDefault(),
                                             Pollen.AIR_QUALITY_TEMPLATE,
                                             pollen, uvIndex, uv,
                                             uvIndexClearSky, clearSky,
                                             airQuality, air));
            }

            catch (Exception e)
            {
                e.printStackTrace();
            }
        });

        
        String uri = String.format(Locale.ENGLISH, Pollen.WEATHER_URL,
                                   lat, lng);

        executor.execute(() ->
        {
            String temperature = "-";
            String precipitation = "-";
            String windSpeed = "-";
            int weatherCode = 0;
            int windDirection = 0;

            // Read the json from the url
            try (JsonReader reader = new JsonReader
                 (new InputStreamReader
                  (new URL(uri).openStream())))
            {
                reader.beginObject();
                while (reader.hasNext())
                {
                    if (Pollen.CURRENT.equals(reader.nextName()))
                    {
                        reader.beginObject();
                        while (reader.hasNext())
                        {
                            switch (reader.nextName())
                            {
                            case Pollen.WEATHER_CODE:
                                weatherCode = reader.nextInt();
                                break;

                            case Pollen.TEMPERATURE_2M:
                                temperature = reader.nextString();
                                break;

                            case Pollen.PRECIPITATION:
                                precipitation = reader.nextString();
                                break;

                            case Pollen.WIND_SPEED_10M:
                                windSpeed = reader.nextString();
                                break;

                            case Pollen.WIND_DIRECTION_10M:
                                windDirection = reader.nextInt();
                                break;

                            default:
                                reader.skipValue();
                                break;
                            }
                        }
                        reader.endObject();
                    }

                    else
                        reader.skipValue();
                }
                reader.endObject();

                message.append("\n\n");
                message.append(String.format
                               (Locale.getDefault(),
                                Pollen.WEATHER_TEMPLATE,
                                Pollen.getWeatherText(weatherCode),
                                Pollen.getWeatherEmoji(weatherCode),
                                temperature, precipitation,
                                windSpeed,
                                Pollen.getWindDirection(windDirection)));

                String items[] = message.toString().split("\n");
                StringBuilder text = new StringBuilder();
                StringBuilder icons = new StringBuilder();
                for (String item: items)
                {
                    if (!item.isEmpty())
                    {
                        if (item.substring(item.lastIndexOf(" ")).length() < 5)
                        {
                            icons.append(item.substring(item.lastIndexOf(" ") + 1));
                            text.append(item.substring(0, item.lastIndexOf(" ")));
                        }

                        else
                            text.append(item);
                    }

                    text.append("\n");
                    icons.append("\n");
                }

                handler.post(() ->
                {
                    // Get preferences
                    SharedPreferences preferences =
                        PreferenceManager.getDefaultSharedPreferences(this);
                    // Get editor
                    SharedPreferences.Editor editor = preferences.edit();
                    editor.putString(Pollen.PREF_TEXT, text.toString());
                    editor.putString(Pollen.PREF_ICONS, icons.toString());
                    editor.apply();
              
                    // Get manager
                    AppWidgetManager appWidgetManager =
                        AppWidgetManager.getInstance(this);
                    ComponentName provider = new
                        ComponentName(this, PollenWidgetProvider.class);

                    int appWidgetIds[] = appWidgetManager
                        .getAppWidgetIds(provider);
                    Intent broadcast = new
                        Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
                    broadcast.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS,
                                       appWidgetIds);
                    sendBroadcast(broadcast);
                });
            }

            catch (Exception e)
            {
                e.printStackTrace();
            }
        });
    }
}
