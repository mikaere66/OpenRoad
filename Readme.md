# NZTA Datasets

The Open Road app provides access to 9 different publicly
available New Zealand Transport Authority (NZTA) APIs, with
information about a wide variety of assets and resources.

Most data is sourced from ArcGIS servers in real-time, using the .geojson format,
and is processed within the app using Kotlin Serialization. An included Room
database stores each dataset's basics, regional info, plus over 60,000 speed zones.

For this app to function **fully**, you will need to provide *your own*
API key from [Google Maps](https://developers.google.com/maps/get-started)