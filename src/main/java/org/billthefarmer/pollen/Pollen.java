////////////////////////////////////////////////////////////////////////////////
//
//  Pollen UK - Android pollen forecast
//
//  Copyright (C) 2017	Bill Farmer
//
//  This program is free software: you can redistribute it and/or modify
//  it under the terms of the GNU General Public License as published by
//  the Free Software Foundation, either version 3 of the License, or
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
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.text.SpannableStringBuilder;
import android.text.method.LinkMovementMethod;
import android.util.JsonReader;
import android.util.JsonToken;
import android.util.Log;
import android.view.GestureDetector;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import org.osmdroid.api.IGeoPoint;
import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapAdapter;
import org.osmdroid.events.ScrollEvent;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.CustomZoomButtonsController;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.CopyrightOverlay;
import org.osmdroid.views.overlay.Overlay;
import org.osmdroid.views.overlay.ScaleBarOverlay;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;

import java.io.InputStreamReader;

import java.net.URL;

import java.text.DateFormat;

import java.util.Collections;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@SuppressWarnings("deprecation")
public class Pollen extends Activity
{
    public final static String TAG = "Pollen";

    public final static String DATE = "date";
    public final static String POLLEN_COUNT = "pollen_count";
    public final static String TEMPERATURE = "temperature";
    public final static String WEATHER = "weather";
    public final static String FORECAST = "forecast";
    public final static String LATITUDE = "latitude";
    public final static String LONGITUDE = "longitude";

    public final static String CURRENT = "current";
    public final static String ALDER_POLLEN = "alder_pollen";
    public final static String BIRCH_POLLEN = "birch_pollen";
    public final static String GRASS_POLLEN = "grass_pollen";
    public final static String MUGWORT_POLLEN = "mugwort_pollen";
    public final static String OLIVE_POLLEN = "olive_pollen";
    public final static String RAGWEED_POLLEN = "ragweed_pollen";
    public final static String UV_INDEX = "uv_index";
    public final static String UV_INDEX_CLEAR_SKY = "uv_index_clear_sky";
    public final static String EUROPEAN_AQI = "european_aqi";
    public final static String TEMPERATURE_2M = "temperature_2m";
    public final static String PRECIPITATION = "precipitation";
    public final static String WEATHER_CODE = "weather_code";
    public final static String WIND_SPEED_10M = "wind_speed_10m";
    public final static String WIND_DIRECTION_10M = "wind_direction_10m";

    public final static String AIR_QUALITY_URL =
        "https://air-quality-api.open-meteo.com/v1/air-quality?"
        + "latitude=%.6f&longitude=%.6f&current=alder_pollen,"
        + "birch_pollen,grass_pollen,mugwort_pollen,olive_pollen,"
        + "ragweed_pollen,uv_index,uv_index_clear_sky,european_aqi";
    public static final String WEATHER_URL =
        "https://api.open-meteo.com/v1/forecast"
        + "?latitude=%.6f&longitude=%.6f"
        + "&current=temperature_2m,precipitation,"
        + "weather_code,wind_speed_10m,wind_direction_10m"
        + "&timezone=auto";
    public final static String POLLEN_TEMPLATE = "Pollen Index: %s";
    public final static String UV_TEMPLATE = "UV Index: %.2f %s";
    public final static String CLEAR_TEMPLATE = "Clear Sky: %.2f %s";
    public final static String AIR_QUALITY_TEMPLATE = "Air Quality: %.0f %s";
    public final static String DIRECTIONS[] =
    {"N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE",
     "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"};
    public final static String POLLEN[][] =
    {{"0 None", "⬜"}, {"1 Low", "🟩"}, {"2 Medium", "🟨"},
     {"3 High", "🟧"}, {"4 Very High", "🟥"}, {"? No Data", "🛑"}};
    public final static String WEATHER_TEMPLATE = "Weather: %s";
    public final static String TEMPERATURE_TEMPLATE = "Temperature: %s°C";
    public final static String PRECIPITATION_TEMPLATE = "Precipitation: %smm";
    public final static String WIND_TEMPLATE = "Wind: %skm/h %s";

    public static final String LOCATION = "location";
    public static final String MAPCENTRE = "mapcentre";
    public static final String ZOOMLEVEL = "zoomlevel";
    public static final String LOCATED = "located";

    public final static String PREF_TEXT = "pref_text";
    public final static String PREF_ICONS = "pref_icons";

    private final static int REQUEST_PERMS = 1;
    private final static int POSTCODE_DELAY = 1000;

    private DateFormat dateFormat;
    private ImageButton button;
    private Location location;
    private MapView map;  
    private MenuItem searchItem;
    private MyLocationNewOverlay myLocation;
    private ProgressBar progressBar;
    private TextOverlay leftOverlay;
    private TextOverlay rightOverlay;
    private TextOverlay pollenOverlay;

    private GestureDetector gestureDetector;
    private ExecutorService executor;
    private Geocoder geocoder;

    private boolean located;
    private boolean started;
    private boolean loaded;

    // onCreate
    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

        Context context = getApplicationContext();
        Configuration.getInstance()
            .setUserAgentValue(BuildConfig.APPLICATION_ID);
        // load/initialize the osmdroid configuration
        Configuration.getInstance()
            .load(context, PreferenceManager
                  .getDefaultSharedPreferences(context));

        setContentView(R.layout.main);

        dateFormat = DateFormat.getDateTimeInstance();

        // Set up the map
        map = (MapView)findViewById(R.id.map);
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.getZoomController()
            .setVisibility(CustomZoomButtonsController
                           .Visibility.SHOW_AND_FADEOUT);
        map.setMultiTouchControls(true);

        List<Overlay> overlayList = map.getOverlays();

        // Add the overlays
        CopyrightOverlay copyright =
            new CopyrightOverlay(this);
        overlayList.add(copyright);
        copyright.setAlignBottom(true);
        copyright.setAlignRight(false);

        ScaleBarOverlay scale = new ScaleBarOverlay(map);
        scale.setAlignBottom(true);
        scale.setAlignRight(true);
        overlayList.add(scale);

        myLocation = new MyLocationNewOverlay(map);
        myLocation.enableFollowLocation();
        myLocation.setEnableAutoStop(true);
        myLocation.runOnFirstFix(() ->
        {
            // Run on UI thread
            map.post(() ->
            {
                // Show location
                button.setImageResource(R.drawable.ic_my_location_white_24dp);
                // Zoom in
                map.getController().setZoom(19.0);
                // Set flag;
                located = true;
            });

            // Get pollen
            if (savedInstanceState == null)
                doPollen(myLocation.getLastFix());
        });
        overlayList.add(myLocation);

        leftOverlay = new TextOverlay(this);
        overlayList.add(leftOverlay);
        leftOverlay.setAlignBottom(false);
        leftOverlay.setAlignRight(false);

        rightOverlay = new TextOverlay(this);
        overlayList.add(rightOverlay);
        rightOverlay.setAlignBottom(false);
        rightOverlay.setAlignRight(true);

        pollenOverlay = new TextOverlay(this);
        overlayList.add(pollenOverlay);
        pollenOverlay.setAlignBottom(false);
        pollenOverlay.setAlignRight(false);
        pollenOverlay.setOffset(40, 40);
        pollenOverlay.setTextSize(16);
        pollenOverlay.setDrawBack(true);


        if (savedInstanceState == null)
        {
            // Zoom map
            map.getController().setZoom(7.0);

            // Get point
            IGeoPoint point = new GeoPoint(52.561928, -1.464854);

            // Centre map
            map.getController().setCenter(point);
        }

        else
        {
            // Get flag
            located = savedInstanceState.getBoolean(LOCATED);

            // Get location
            location = savedInstanceState.getParcelable(LOCATION);

            // Set zoom
            map.getController().setZoom(savedInstanceState
                                        .getDouble(ZOOMLEVEL));
            // Get centre
            Location centre = savedInstanceState.getParcelable(MAPCENTRE);
            IGeoPoint point = new GeoPoint(centre);

            // Centre map
            map.getController().setCenter(point);
        }

        // Map listener
        map.addMapListener(new MapAdapter()
        {
            public boolean onScroll(ScrollEvent event)
            {
                if (located)
                {
                    // Show location from map
                    if (!myLocation.isFollowLocationEnabled())
                    {
                        // Show scrolled location (No height or accuracy)
                        IGeoPoint point = map.getMapCenter();
                        Location location = new Location("MapView");
                        location.setLatitude(point.getLatitude());
                        location.setLongitude(point.getLongitude());
                        showLocation(location);
                        doPollen(null);
                    }

                    else
                    {
                        // Show location from fix
                        showLocation(myLocation.getLastFix());
                    }
                }

                return true;
            }
        });

        // Gesture detector
        gestureDetector = new GestureDetector(this, new GestureListener(this));
        map.setOnTouchListener((v, event) ->
        {
            gestureDetector.onTouchEvent(event);
            return v.performClick();
        });

        // Executor
        executor = Executors.newSingleThreadExecutor();
        geocoder = new Geocoder(this);

        button = findViewById(R.id.locate);
        button.setOnClickListener((v) ->
        {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED)
            {
                requestPermissions(new String[]
                {Manifest.permission.ACCESS_FINE_LOCATION,
                 Manifest.permission.ACCESS_COARSE_LOCATION,
                 Manifest.permission.READ_EXTERNAL_STORAGE,
                 Manifest.permission.WRITE_EXTERNAL_STORAGE},
                                   REQUEST_PERMS);
                return;
            }

            // Resume following
            myLocation.enableFollowLocation();
            // Centre map
            map.getController().animateTo(myLocation.getMyLocation());
            // Set zoom
            map.getController().setZoom(19.0);
            showLocation(myLocation.getLastFix());
            progressBar.setVisibility(View.GONE);
        });

        progressBar = findViewById(R.id.progress);

        // Check permissions
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
        {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED)
            {
                requestPermissions(new String[]
                {Manifest.permission.ACCESS_FINE_LOCATION,
                 Manifest.permission.ACCESS_COARSE_LOCATION,
                 Manifest.permission.READ_EXTERNAL_STORAGE,
                 Manifest.permission.WRITE_EXTERNAL_STORAGE},
                                   REQUEST_PERMS);
                return;
            }
        }
    }

    @Override
    public void onResume()
    {
        super.onResume();
        // this will refresh the osmdroid configuration on resuming.
        // if you make changes to the configuration, use
        Configuration.getInstance()
            .load(this, PreferenceManager
                  .getDefaultSharedPreferences(this));
        map.onResume(); // needed for compass, my location overlays,
                        // v6.0.0 and up

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED)
        {
            requestPermissions(new String[]
            {Manifest.permission.ACCESS_FINE_LOCATION,
             Manifest.permission.ACCESS_COARSE_LOCATION,
             Manifest.permission.READ_EXTERNAL_STORAGE,
             Manifest.permission.WRITE_EXTERNAL_STORAGE},
                               REQUEST_PERMS);
            return;
        }
    }

    // onPause
    @Override
    public void onPause()
    {
        super.onPause();
        // this will refresh the osmdroid configuration on resuming.
        // if you make changes to the configuration, use
        Configuration.getInstance()
            .save(this, PreferenceManager
                  .getDefaultSharedPreferences(this));
        map.onPause();  // needed for compass, my location overlays,
                        // v6.0.0 and up

        // Update widget
        Intent update = new Intent(this, PollenWidgetUpdate.class);
        startService(update);
    }

    // onSaveInstanceState
    @Override
    public void onSaveInstanceState(Bundle outState)
    {
        super.onSaveInstanceState(outState);

        outState.putBoolean(LOCATED, located);

        outState.putParcelable(LOCATION, location);
        IGeoPoint geopoint = map.getMapCenter();
        Location centre = new Location("MapView");
        centre.setLatitude(geopoint.getLatitude());
        centre.setLongitude(geopoint.getLongitude());
        outState.putParcelable(MAPCENTRE, centre);
        outState.putDouble(ZOOMLEVEL, map.getZoomLevelDouble());
    }

    // onCreateOptionsMenu
    @Override
    public boolean onCreateOptionsMenu(Menu menu)
    {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main, menu);
        return true;
    }

    // On options item selected
    @Override
    public boolean onOptionsItemSelected(MenuItem item)
    {
	// Get id
	int id = item.getItemId();
	switch (id)
	{
            // Help
        case R.id.action_help:
            help();
            break;

            // About
        case R.id.action_about:
            about();
            break;

        default:
            return super.onOptionsItemSelected(item);
        }

        return true;
    }

    // onRequestPermissionsResult
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults)
    {
        switch (requestCode)
        {
        case REQUEST_PERMS:
            for (int i = 0; i < grantResults.length; i++)
            {
                if (permissions[i].equals(Manifest.permission
                                          .ACCESS_COARSE_LOCATION) &&
                    grantResults[i] == PackageManager.PERMISSION_GRANTED)
                {
                    // Resume following
                    myLocation.enableFollowLocation();
                    // Centre map
                    map.getController().animateTo(myLocation.getMyLocation());
                    // Set zoom
                    map.getController().setZoom(19.0);
                    showLocation(myLocation.getLastFix());
                }
            }
        }
    }

    // Show location
    private void showLocation(Location location)
    {
        if (location == null)
            return;

	float  acc = location.getAccuracy();
	double lat = location.getLatitude();
	double lng = location.getLongitude();
	double alt = location.getAltitude();

	String latString = Location.convert(lat, Location.FORMAT_DEGREES);
	String lngString = Location.convert(lng, Location.FORMAT_DEGREES);

        List<String> rightList = new ArrayList<String>();
        rightList.add(String.format(Locale.getDefault(),
                                   "%s, %s", latString, lngString));
        if (alt > 0.0)
        {
            rightList.add(String.format(Locale.getDefault(),
                                        "Altitude: %1.0fm", alt));
            rightList.add(String.format(Locale.getDefault(),
                                        "Accuracy: %1.0fm", acc));
        }
        rightOverlay.setText(rightList);

        List<String> leftList = new ArrayList<String>();
        String date = dateFormat.format(new Date());
        leftList.add(date);
        leftOverlay.setText(leftList);
        map.invalidate();
    }

    // doPollen
    private void doPollen(Location location)
    {
        // Clear overlay
        if (location == null)
        {
            pollenOverlay.setText(Collections.<String>emptyList());
            map.invalidate();
            return;
        }

        // Started
        if (started)
            return;

        started = true;

        double lat = location.getLatitude();
	double lng = location.getLongitude();
        String url = String.format(Locale.ENGLISH, AIR_QUALITY_URL, lat, lng);

        // Build message
        List<String> textList = new ArrayList<>();
        List<String> iconList = new ArrayList<>();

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

            JsonToken token = JsonToken.NULL;

            // Read the json from the url
            try (JsonReader reader = new JsonReader
                 (new InputStreamReader
                  (new URL(url).openStream())))
            {
                reader.beginObject();
                while (reader.hasNext())
                {
                    if (CURRENT.equals(reader.nextName()))
                    {
                        reader.beginObject();
                        while (reader.hasNext())
                        {
                            switch (reader.nextName())
                            {
                            case ALDER_POLLEN:
                                if (JsonToken.NULL == reader.peek())
                                    reader.skipValue();

                                else
                                    alderPollen = reader.nextInt();
                                break;

                            case BIRCH_POLLEN:
                                if (JsonToken.NULL == reader.peek())
                                    reader.skipValue();

                                else
                                    birchPollen = reader.nextInt();
                                break;

                            case GRASS_POLLEN:
                                if (JsonToken.NULL == reader.peek())
                                    reader.skipValue();

                                else
                                    grassPollen = reader.nextInt();
                                break;

                            case MUGWORT_POLLEN:
                                if (JsonToken.NULL == reader.peek())
                                    reader.skipValue();

                                else
                                    mugwortPollen = reader.nextInt();
                                break;

                            case OLIVE_POLLEN:
                                if (JsonToken.NULL == reader.peek())
                                    reader.skipValue();

                                else
                                    olivePollen = reader.nextInt();
                                break;

                            case RAGWEED_POLLEN:
                                if (JsonToken.NULL == reader.peek())
                                    reader.skipValue();

                                else
                                    ragweedPollen = reader.nextInt();
                                break;

                            case UV_INDEX:
                                uvIndex = reader.nextDouble();
                                break;

                            case UV_INDEX_CLEAR_SKY:
                                uvIndexClearSky = reader.nextDouble();
                                break;

                            case EUROPEAN_AQI:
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

                String pollen[] = getPollenText(alderPollen + birchPollen +
                                                olivePollen, grassPollen,
                                                mugwortPollen + ragweedPollen);
                textList.add(String.format(Locale.getDefault(),
                                           POLLEN_TEMPLATE, pollen[0]));
                iconList.add(pollen[1]);
                String uv[] = getUVText(uvIndex);
                textList.add(String.format(Locale.getDefault(),
                                           UV_TEMPLATE, uvIndex, uv[0]));
                iconList.add(uv[1]);
                String clearSky[] = getUVText(uvIndexClearSky);
                textList.add(String.format(Locale.getDefault(),
                                           CLEAR_TEMPLATE, uvIndexClearSky,
                                           clearSky[0]));
                iconList.add(clearSky[1]);
                String air[] = getAirQualityText(airQuality);
                textList.add(String.format(Locale.getDefault(),
                                           AIR_QUALITY_TEMPLATE, airQuality,
                                           air[0]));
                iconList.add(air[1]);
            }

            catch (Exception e)
            {
                map.post(() ->
                {
                    progressBar.setVisibility(View.GONE);
                    alertDialog(R.string.appName,
                                e.getMessage() + "\n" + url,
                                android.R.string.ok);
                } );
                e.printStackTrace();
                Log.d(TAG, e.getMessage() + "\n" + url);
            }
        });

        
        String uri = String.format(Locale.ENGLISH, WEATHER_URL, lat, lng);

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
                    if (CURRENT.equals(reader.nextName()))
                    {
                        reader.beginObject();
                        while (reader.hasNext())
                        {
                            switch (reader.nextName())
                            {
                            case WEATHER_CODE:
                                weatherCode = reader.nextInt();
                                break;

                            case TEMPERATURE_2M:
                                temperature = reader.nextString();
                                break;

                            case PRECIPITATION:
                                precipitation = reader.nextString();
                                break;

                            case WIND_SPEED_10M:
                                windSpeed = reader.nextString();
                                break;

                            case WIND_DIRECTION_10M:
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

                textList.add("");
                iconList.add("");
                textList.add(String.format(Locale.getDefault(),
                                           WEATHER_TEMPLATE,
                                           getWeatherText(weatherCode)));
                iconList.add(getWeatherEmoji(weatherCode));
                textList.add(String.format(Locale.getDefault(),
                                           TEMPERATURE_TEMPLATE,
                                           temperature));
                textList.add(String.format(Locale.getDefault(),
                                           PRECIPITATION_TEMPLATE,
                                           precipitation));
                textList.add(String.format(Locale.getDefault(),
                                           WIND_TEMPLATE,
                                           windSpeed,
                                           getWindDirection(windDirection)));

                map.post(() ->
                {
                    progressBar.setVisibility(View.GONE);
                    pollenOverlay.setText(textList);
                    pollenOverlay.setIcons(iconList);
                    map.invalidate();
                    started = false;
                });
            }

            catch (Exception e)
            {
                map.post(() ->
                {
                    progressBar.setVisibility(View.GONE);
                    alertDialog(R.string.appName,
                                e.getMessage() + "\n" + uri,
                                android.R.string.ok);
                } );
                e.printStackTrace();
                Log.d(TAG, e.getMessage() + "\n" + uri);
                started = false;
            }
        });
    }

    // getWeatherEmoji
    public static String getWeatherEmoji(int code)
    {
        switch (code)
        {
        case 0:
            return "☀️";
        case 1:
            return "🌤️";
        case 2:
            return "⛅";
        case 3:
            return "☁️";
        case 45:
        case 48:
            return "🌫️";
        case 51:
        case 53:
        case 55:
            return "🌦️";
        case 56:
        case 57:
        case 61:
        case 63:
        case 65:
        case 66:
        case 67:
        case 80:
        case 81:
        case 82:
            return "🌧️";
        case 71:
        case 73:
        case 75:
        case 77:
        case 85:
        case 86:
            return "🌨️";
        case 95:
        case 96:
        case 97:
        case 99:
            return "⛈️";
        default:
            return "🌡️";
        }
    }

    // getWeatherEmoji
    public static String getWeatherText(int code)
    {
        switch (code)
        {
        case 0:
            return "Clear sky";
        case 1:
            return "Mainly clear";
        case 2:
            return "Partly cloudy";
        case 3:
            return "Overcast";
        case 45:
        case 48:
            return "Fog";
        case 51:
            return "Light drizzle";
        case 53:
            return "Moderate drizzle";
        case 55:
            return "Dense drizzle";
        case 56:
            return "Light freezing drizzle";
        case 57:
            return "Light freezing drizzle";
        case 61:
            return "Slight rain";
        case 63:
            return "Moderate rain";
        case 65:
            return "Heavy rain";
        case 66:
            return "Light freezing rain";
        case 67:
            return "Heavy freezing rain";
        case 71:
            return "Slight snowfall";
        case 73:
            return "Moderate snowfall";
        case 75:
            return "Heavy snowfall";
        case 77:
            return "Snow grains";
        case 80:
            return "Slight rain showers";
        case 81:
            return "Moderate rain showers";
        case 82:
            return "Violent rain showers";
        case 85:
            return "Slight snow showers";
        case 86:
            return "Heavy snow showers";
        case 95:
        case 96:
            return "Thunderstorm";
        case 97:
        case 99:
            return "Heavy thunderstorm";
        default:
            return "-";
        }
    }

    // getWindDirection
    public static String getWindDirection(int dir)
    {
        if (dir < 0 || dir > 359)
            return "-";

        int index = ((int) Math.round((dir + 12.25) / 22.5)) % 16;
        return DIRECTIONS[index];
    }

    // getPollenText
    public static String[] getPollenText(int tree, int grass, int weed)
    {
        if ((tree + grass + weed) < 0)
            return POLLEN[5];

        else if ((tree + grass + weed) == 0)
            return POLLEN[0];

        if (tree <= 14)
            tree = 1; // Low

        else if (tree <= 89)
            tree = 2; // Moderate

        else if (tree <= 499)
            tree = 3; // High

        else
            tree = 4; // Very High

        if (grass <= 4)
            grass = 1; // Low

        else if (grass <= 19)
            grass = 2; // Moderate

        else if (grass <= 199)
            grass = 3; // High

        else
            grass = 4; // Very High

        if (weed <= 9)
            weed = 1; // Low

        else if (weed <= 49)
            weed = 2; // Moderate

        else if (weed <= 499)
            weed = 3; // High

        else
            weed = 4; // Very High

        int pollen = Math.max(tree, Math.max(grass, weed));

        return POLLEN[pollen];   
    }

    // getUVText
    public static String[] getUVText(double uv)
    {
        if (uv <= 2.0)
            return new String[] {"Low", "🟩"}; // Green

        else if (uv <= 5.0)
            return new String[] {"Moderate", "🟨"}; // Yellow

        else if (uv <= 7.0)
            return new String[] {"High", "🟧"}; // Orange

        else if (uv <= 10.0)
            return new String[] {"Very High", "🟥"}; // Red

        else
            return new String[] {"Extreme", "🟪"}; // Purple
    }

    // getAirQualityText
    public static String[] getAirQualityText(double value)
    {
        if (value <= 19)
            return new String[] {"Good", "🟩"}; // Green

        else if (value <= 39)
            return new String[] {"Fair", "🟨"}; // Yellow

        else if (value <= 59)
            return new String[] {"Moderate", "🟧"}; // Orange

        else if (value <= 79)
            return new String[] {"Poor", "🟥"}; // Red

        else if (value <= 99)
            return new String[] {"Very Poor", "🟪"}; // Purple

        else
            return new String[] {"Extremely Poor", "⬛"}; // Black
    }

    // help
    private void help()
    {
        // Start help activity
        Intent intent = new Intent(this, Help.class);
        startActivity(intent);
    }

    // about
    private void about()
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(R.string.appName);

        SpannableStringBuilder spannable =
            new SpannableStringBuilder(getText(R.string.version));
        Pattern pattern = Pattern.compile("%s");
        Matcher matcher = pattern.matcher(spannable);
        if (matcher.find())
            spannable.replace(matcher.start(), matcher.end(),
                              BuildConfig.VERSION_NAME);
        matcher.reset(spannable);
        if (matcher.find())
            spannable.replace(matcher.start(), matcher.end(),
                              dateFormat.format(BuildConfig.BUILT));
        builder.setMessage(spannable);

        // Add the button
        builder.setPositiveButton(android.R.string.ok, null);

        // Create the AlertDialog
        Dialog dialog = builder.show();

        // Set movement method
        TextView text = dialog.findViewById(android.R.id.message);
        if (text != null)
            text.setMovementMethod(LinkMovementMethod.getInstance());
    }

    // alertDialog
    private void alertDialog(int title, String message, int neutralButton)
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);
        builder.setMessage(message);

        // Add the buttons
        builder.setNeutralButton(neutralButton, null);

        // Create the AlertDialog
        builder.show();
    }

    // GestureListener
    private class GestureListener
        extends GestureDetector.SimpleOnGestureListener
    {
        Context context;

        // GestureListener
        GestureListener(Context context)
        {
            this.context = context;
        }

        // onSingleTapConfirmed
        @Override
        public boolean onSingleTapConfirmed(MotionEvent e)
        {
            // Get point
            IGeoPoint point = map.getProjection()
                .fromPixels((int) e.getX(), (int) e.getY());
            Location location = new Location("Pollen");
            location.setLatitude(point.getLatitude());
            location.setLongitude(point.getLongitude());
            progressBar.setVisibility(View.VISIBLE);
            doPollen(location);
            return true;
        }
    }
}
