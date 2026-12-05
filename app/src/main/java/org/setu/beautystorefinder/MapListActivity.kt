package org.setu.beautystorefinder

import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.CopyrightOverlay
import android.widget.Button
import android.content.Intent
import android.view.View
import android.widget.Toast
import androidx.core.content.ContextCompat

import org.setu.beautystorefinder.models.BeautyStoreModel

/**
 * Displays all saved beauty stores as markers on an OpenStreetMap map
 *
 * Uses AppData.beautyStores.findAll() to retrieve store details and coordinates
 * When a marker is selected, the map centres on that store and displays
 * its name, description and image
 *
 * Also connects to AddEditActivity, allowing a selected store to be edited
 * directly from the map using its saved ID
 */

class MapListActivity : AppCompatActivity() {
    private lateinit var mapView: MapView

    // References to the views that display the selected store's information
    private lateinit var txtTitle: TextView
    private lateinit var txtDescription: TextView
    private lateinit var imgPlace: ImageView

    // Stores the ID of the selected marker so it can be deleted or reloaded
    private var selectedStoreId: Long? = null
    private lateinit var editButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map_list)

        // Initialise views defined in activity_map.xml
        mapView = findViewById(R.id.mapList)
        txtTitle = findViewById(R.id.mapTitleText)
        txtDescription = findViewById(R.id.mapDescText)
        imgPlace = findViewById(R.id.mapImageView)

        editButton = findViewById(R.id.mapEditButton)

        // Opens AddEditActivity with the selected store's ID
        // AddEditActivity uses this ID to retrieve and edit the existing record

        editButton.setOnClickListener {
            selectedStoreId?.let { id ->
                val intent = Intent(this, AddEditActivity::class.java)
                intent.putExtra("id", id)
                startActivity(intent)
            }
        }

        // Return to the main menu without creating another MainActivity
        findViewById<Button>(R.id.mapReturnButton).setOnClickListener {
            finish()
        }

        // Configure OpenStreetMap using the MAPNIK tile source
        // Multi touch controls allow zooming and moving around the map
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        // Show map attribution
        mapView.overlays.add(CopyrightOverlay(this))

        // Load beauty stores and display their markers
        loadMarkers()
    }

    /**
     * Retrieves saved beauty stores and displays them as map markers
     *
     * Called during onCreate() and again from onResume() after editing
     * Uses BeautyStoreModel.x and y as latitude and longitude
     *
     * centreOnFirst controls whether the map starts at the first saved store
     */
    private fun loadMarkers(centreOnFirst: Boolean = true) {

        // Remove existing store markers before reloading to avoid duplicates
        mapView.overlays.removeAll { it is Marker }

        // Retrieve the saved BeautyStoreModel objects through AppData
        val beautyStores = AppData.beautyStores.findAll()


        if (beautyStores.isEmpty()) {
            Toast.makeText(
                this,
                "No beauty stores saved yet!",
                Toast.LENGTH_SHORT
            ).show()
        }

        beautyStores.forEach { store ->
            // Creates a geographical position using the store's saved coordinates

            val position = GeoPoint(
                store.x,
                store.y
            )

            // Each beauty store is represented by an individual map marker
            val marker = Marker(mapView)

            marker.position = position
            marker.title = store.title
            marker.snippet = store.description

            // Use the same shopping bag icon as the Map Picker.
            marker.icon = ContextCompat.getDrawable(
                this,
                R.drawable.ic_shopping_bag_24
            )

            // Position the market so its bottom points to the store's location
            marker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )

            // Handle marker selection
            marker.setOnMarkerClickListener { clickedMarker, _ ->

                // Update the store information panel for the selected marker
                displayStore(store)

                // Centres and zooms the map on the selected beauty store marker
                mapView.controller.animateTo(clickedMarker.position)
                mapView.controller.setZoom(18.0)

                // Return true to idnciate that the click has been handled
                true
            }

            mapView.overlays.add(marker)
        }

        // Centre map on first beauty store if one exists
        if(centreOnFirst) {
            beautyStores.firstOrNull()?.let { first ->

                mapView.controller.setZoom(12.0)

                mapView.controller.setCenter(
                    GeoPoint(first.x, first.y)
                )
            }
        }

        // Requests a redraw so that the markers appear on the map
        mapView.invalidate()
    }

    /**
     * Displays the selected beauty store's details below the map
     * Called when the user selects a marker and when returning from editing
     *
     * Stores the selected ID so the Edit button knows which record to open
     */
    private fun displayStore(store: BeautyStoreModel) {

        selectedStoreId = store.id
        editButton.visibility = View.VISIBLE

        txtTitle.text = store.title

        txtDescription.text = store.description

        // converts the saved image URI into an android Uri for display
        if (store.imageUri != null) {
            imgPlace.setImageURI(
                Uri.parse(store.imageUri)
            )
        } else {
            // Clear the image if this store has no selected photo
            imgPlace.setImageDrawable(null)
        }
    }


    /**
     * Resumes the map and refreshes the selected store after returning
     * from AddEditActivity
     *
     * Reloads the markers without centring on the first store,
     * then centres on the previously selected store instead
     */

    override fun onResume() {
        super.onResume()
        mapView.onResume()

        if (selectedStoreId != null) {
            loadMarkers(centreOnFirst = false)

            val store = AppData.beautyStores.findOne(selectedStoreId!!)

            if (store != null) {
                displayStore(store)
                mapView.controller.setCenter(GeoPoint(store.x, store.y))
                mapView.controller.setZoom(18.0)
            }
        }
    }

    // Pauses the Mapview when the activity is paused
    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    // releases the mapview resources when the activity is destroyed
    override fun onDestroy() {
        mapView.onDetach()
        super.onDestroy()
    }

    // clears cached map titles when android reports low memory
    override fun onLowMemory() {
        super.onLowMemory()

        mapView.tileProvider.clearTileCache()
        mapView.invalidate()
    }
}

