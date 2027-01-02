# ![Logo](src/main/res/drawable-xhdpi/ic_launcher.png) Pollen [![.github/workflows/build.yml](https://github.com/billthefarmer/pollen/actions/workflows/build.yml/badge.svg)](https://github.com/billthefarmer/pollen/actions/workflows/build.yml)
### Pollen - show UK pollen forecast

![Pollen](https://github.com/billthefarmer/billthefarmer.github.io/raw/master/images/Pollen.png) ![Widget](https://github.com/billthefarmer/billthefarmer.github.io/raw/master/images/Widget.png)

The app shows an [OpenStreetMap](https://www.openstreetmap.org/) which
will zoom in to your location once it has a fix. The pollen index, UV
index, UV clear sky, air quality, weather, temperature, precipitation
and wind appear on the display.

You may pan and zoom the map to any location in Europe and touch the
map to show the data there. Touch the blue **Locate** button to return
to your current location.

The data is sourced from [Open-Meteo](https://open-meteo.com/). If
there is no pollen data the app will show **? No Data 🛑**. The pollen
data is removed from the screen when the map is moved. This is because
there is a limit on the API used.

## Toolbar
There are two icons on the toolbar.

 + **Help** &ndash; Show the help text
 + **About**  &ndash; Show info about the app

## Location
The map shows a person icon in a blue shaded circle. The size of the
circle indicates the accuracy of the location. If the app thinks you
are moving, the person icon is replaced by an arrow. The current time
and date, OS six figure reference, and OS twelve figure reference are
shown in the left upper corner of the map. The current longitude,
latitude, altitude and accuracy are shown in the right upper corner of
the map. If the map is moved, these figures will change to the
current map centre.

## Navigate
You can pan and zoom the map using pinch, expand, and swipe gestures,
and by using the zoom in and out buttons. The floating blue **Locate**
button will return the map to your current location. The button icon
centre is filled in once the app has a fix.

## Widget
The app widget will show the air quality and weather data from the
current location. Tap the refresh button to update.

## Permissions
The app will ask for location and file access permissions. The
location permission is to find out where you are. The file access
permission is so the mapping function can cache map tiles. If map
tiles are cached, there is a limited amount of mapping available
without internet access, otherwise map tiles will be downloaded every
time the app is used.
