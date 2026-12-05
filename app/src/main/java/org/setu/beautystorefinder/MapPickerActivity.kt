package org.setu.beautystorefinder


import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.ViewAnimator
import androidx.appcompat.app.AppCompatActivity
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import androidx.core.content.ContextCompat

/**
 * Allows the user to select a beauty store's location using OpenStreetMap (OSM)
 *
 * Opened from AddEditActivity when the user presses the location button
 * Receives any existing coordinates through Intent extras and returns the
 * selected latitude and longitude to AddEditActivity when confirmed
 *
 * Also retrieves saved stores from AppData.beautyStores so their locations
 * can be displayed as markers while the user is choosing a new location
 */
class MapPickerActivity : AppCompatActivity() {
    private lateinit var map: MapView

    // Stores the selected map coordinates and the marker used to display them.
    private var selectedPoint: GeoPoint? = null
    private var marker: Marker? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Set the OSM user agent before loading map tiles
        Configuration.getInstance().userAgentValue = packageName
        setContentView(R.layout.activity_map_picker)

        // Initalise the map using OSM's MAPNIK tiles
        // Multi Touch Controls allows the user to zoom and move around the map.
        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true)

        // Read coordinates passed from AddEditActivity
        // If none were provided, use the default location in Waterford
        val lat = intent.getDoubleExtra("latitude", 52.245954)
        val lon = intent.getDoubleExtra("longitude", -7.139539)
        val start = GeoPoint(lat, lon)


        // Centres the map on the starting coordinates and displays a marker
        map.controller.setZoom(18.0)
        map.controller.setCenter(start)
        setSelectedPoint(start)

        // Show markers for stores already saved in BeautyStoreMemStore.
        showExistingMarkers()

        /**
         * Detects taps and long presses on the map
         * Both interactions update the selected coordinates and marker
         */
        val receiver = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(point: GeoPoint): Boolean {
                setSelectedPoint(point)
                return true
            }

            override fun longPressHelper(point: GeoPoint): Boolean {
                setSelectedPoint(point)
                return true
            }
        }

        // Register the map event listener with OSM
        map.overlays.add(MapEventsOverlay(receiver))


        // Return the chosen coordinates to AddEditActivity when confirmed.
        findViewById<Button>(R.id.confirmLocationButton).setOnClickListener {
            val point = selectedPoint ?: return@setOnClickListener

            // Return the coordinates using the same Intent extra names
            // that AddEditActivity reads in its MapPicker result callback
            val result = intent
                .putExtra("latitude", point.latitude)
                .putExtra("longitude", point.longitude)

            setResult(Activity.RESULT_OK, result)
            finish()
        }
    }

    /**
     * Updates the selected location marker whenever the user chooses
     * another position on the map
     *
     * Called during onCreate() for the initial location and
     * by MapEventsReceiver when the user taps or long presses the map
     */

    private fun setSelectedPoint(point: GeoPoint) {
        selectedPoint = point

        // Create the marker only once, then move it for later selections
        if (marker == null) {
            marker = Marker(map).apply {
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                icon = ContextCompat.getDrawable(this@MapPickerActivity, R.drawable.ic_shopping_bag_24)
            }
            map.overlays.add(marker)
        }

        marker?.position = point
        marker?.title = "Selected location"

        // Redraws the map so the updates marker position is visible
        map.invalidate()
    }

    /**
     * Resume OSM's MapView when this Activity becomes active
     * Works with onPause() to manage the map lifecycle
     */
    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    // Puase OSM's Mapview when the Activity is no longer active.
    override fun onPause() {
        map.onPause()
        super.onPause()
    }

    /**
     * Displays existing beauty stores as markers on the map
     *
     * Uses AppData.beautyStores.findAll() to retrieve saved BeautyStoreModel
     * objects and their latitude/longitude coordinates
     *
     * Called once during onCreate(), after the map has been initialised
     */

    private fun showExistingMarkers() {
        val stores = AppData.beautyStores.findAll()

        stores.forEach { store ->
            // BeautyStoreModel.x is latitude and y is longitude
            val point = GeoPoint(
                store.x, // latitude
                store.y  // longitude
            )

            // Create a market with the saved store's name and description
            val marker = Marker(map).apply {
                position = point
                title = store.title
                snippet = store.description
                setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM

                )
                icon = ContextCompat.getDrawable(this@MapPickerActivity, R.drawable.ic_shopping_bag_24)
            }

            map.overlays.add(marker)
        }

        // Refresh the map to display the saved store markers
        map.invalidate()
    }
}
