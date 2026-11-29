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

import org.setu.beautystorefinder.models.BeautyStoreModel

class MapListActivity : AppCompatActivity() {
    private lateinit var mapView: MapView

    private lateinit var txtTitle: TextView
    private lateinit var txtDescription: TextView
    private lateinit var imgPlace: ImageView

    private var selectedStoreId: Long? = null
    private lateinit var editButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map_list)

        // Initialise views
        mapView = findViewById(R.id.mapList)
        txtTitle = findViewById(R.id.mapTitleText)
        txtDescription = findViewById(R.id.mapDescText)
        imgPlace = findViewById(R.id.mapImageView)

        editButton = findViewById(R.id.mapEditButton)

        editButton.setOnClickListener {
            selectedStoreId?.let { id ->
                val intent = Intent(this, AddEditActivity::class.java)
                intent.putExtra("id", id)
                startActivity(intent)
            }
        }

        // Return to the main menu
        findViewById<Button>(R.id.mapReturnButton).setOnClickListener {
            finish()
        }

        // Configure OpenStreetMap
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        // Show map attribution
        mapView.overlays.add(CopyrightOverlay(this))

        // Load beauty stores
        loadMarkers()
    }

    private fun loadMarkers(centreOnFirst: Boolean = true) {

        // Remove existing store markers before reloading
        mapView.overlays.removeAll { it is Marker }

        val beautyStores = AppData.beautyStores.findAll()


        if (beautyStores.isEmpty()) {
            Toast.makeText(
                this,
                "No beauty stores saved yet!",
                Toast.LENGTH_SHORT
            ).show()
        }

        beautyStores.forEach { store ->

            val position = GeoPoint(
                store.x,
                store.y
            )

            val marker = Marker(mapView)

            marker.position = position
            marker.title = store.title
            marker.snippet = store.description

            marker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )

            // Handle marker selection
            marker.setOnMarkerClickListener { clickedMarker, _ ->

                displayStore(store)

                // Centres and zooms the map on the selected beauty store marker
                mapView.controller.animateTo(clickedMarker.position)
                mapView.controller.setZoom(18.0)

                // Return true to consume the click
                true
            }

            mapView.overlays.add(marker)
        }

        // Centre map on first beauty store
        if(centreOnFirst) {
            beautyStores.firstOrNull()?.let { first ->

                mapView.controller.setZoom(12.0)

                mapView.controller.setCenter(
                    GeoPoint(first.x, first.y)
                )
            }
        }

        mapView.invalidate()
    }

    private fun displayStore(store: BeautyStoreModel) {

        selectedStoreId = store.id
        editButton.visibility = View.VISIBLE

        txtTitle.text = store.title

        txtDescription.text = store.description

        if (store.imageUri != null) {
            imgPlace.setImageURI(
                Uri.parse(store.imageUri)
            )
        } else {
            imgPlace.setImageDrawable(null)
        }
    }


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

    override fun onPause() {
        super.onPause()
        mapView.onPause()
    }

    override fun onDestroy() {
        mapView.onDetach()
        super.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()

        mapView.tileProvider.clearTileCache()
        mapView.invalidate()
    }
}

