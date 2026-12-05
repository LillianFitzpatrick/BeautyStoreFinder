package org.setu.beautystorefinder


import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.setu.beautystorefinder.models.BeautyStoreModel
import android.widget.SearchView
import androidx.appcompat.app.AlertDialog
import timber.log.Timber

/**
 * Displays the saved beauty stores in a RecyclerView
 *
 * Uses AppData.beautyStores to retrieve and delete saved stores
 * Uses BeautyStoreAdapter to display each store in a card
 * Uses OnBeautyStoreListener to handle clicks and long presses
 *
 * Opens AddEditActivity when a store is selected for editing
 */
class StoreListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: BeautyStoreAdapter

    private lateinit var searchView: SearchView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_store_list)

        recyclerView =
            findViewById(R.id.storesRecyclerView)


        // Display saved stores and handle item click/long press actions
        // The adapter gets its data from BeautyStoreMemStore through AppData
        adapter = BeautyStoreAdapter(
            stores = AppData.beautyStores.findAll(),


            // OnBeautyListener passes user interactions
            // from BeautyStoreAdapter back to this Activity.
            listener = object : OnBeautyStoreListener {

                override fun onBeautyStoreClick(store: BeautyStoreModel) {
                    editStore(store)
                }

                override fun onBeautyStoreLongClick(store: BeautyStoreModel): Boolean {
                    deleteStore(store)
                    return true
                }
            }
        )


        // Arranges the RecyclerView items in a vertical scrolling list
        recyclerView.layoutManager =
            LinearLayoutManager(this)

        recyclerView.adapter = adapter

        //Search - Updated the displayed stores as the user types in the search bar
        // Calls filterStores() for each change to the search query
        searchView = findViewById(R.id.storeSearchView)

        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {

            override fun onQueryTextSubmit(query: String?): Boolean {
                return false
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                filterStores(newText.orEmpty())
                return true
            }
        })



        val returnButton =
            findViewById<Button>(R.id.returnButton)

        // Closes this Activity and returns to the previous screen.
        // finish() avoids creating another MainActivity instance

        returnButton.setOnClickListener {
            finish()

//            startActivity(
//                Intent(this, MainActivity::class.java)
//            )
        }
    }

    /**
     * Called when the Activity becomes active again
     * Refreshes the store list after returning from AddEditActivity,
     * while keeping the user's current search query
     */
    override fun onResume() {
        super.onResume()

        if (::adapter.isInitialized  && ::searchView.isInitialized) {

            //adapter.updateStores(
            //    AppData.beautyStores.findAll()
           // )

            // Keeps the search updated after editing or deleting
            filterStores(searchView.query.toString())
        }
    }

    /**
     * Opens AddEditActivity with the selected store's ID
     * Called by onBeautyStoreClick() when a RecyclerView item is tapped
     *
     * AddEditActivity reads the "id" Intent extra to load
     * the existing store and display its details for editing
     */

    private fun editStore(store: BeautyStoreModel) {

        Timber.d("Editing beauty store id=${store.id}, title=${store.title}")



        val intent =
            Intent(this, AddEditActivity::class.java)

        intent.putExtra("id", store.id)

        startActivity(intent)
    }

    /**
     * Shows a confirmation dialog before deleting a store
     * Called by onBeautyStoreLongClick() when a card is long pressed
     *
     * If confirmed, BeautyStoreMemStore.delete() removes the record
     * and saves the updated list to the JSON file
     */

    private fun deleteStore(store: BeautyStoreModel) {

        // https://developer.android.com/develop/ui/views/components/dialogs
        // https://developer.android.com/reference/androidx/appcompat/app/AlertDialog.Builder

        AlertDialog.Builder(this)
            .setTitle("Delete Beauty Store")
            .setMessage("Are you sure you want to delete ${store.title}?")
            .setPositiveButton("Delete"){dialog, which ->

                AppData.beautyStores.delete(store.id)
                Timber.d("Deleted beauty store id=${store.id}, title=${store.title}")
                filterStores(searchView.query.toString())
            }
            .setNegativeButton("Cancel", null)
            .show()

    }


    /**
     * Filters beauty stores by store name or brand
     * Called by the SearchView, onResume() and after deletion
     *
     * Uses findAll() to retrieve stores from BeautyStoreMemStore,
     * then passes the filtered results to BeautyStoreAdapter.
     */
    private fun filterStores(query: String){
        // ignores uppercase/lowercase when matching store names or brands
        val filteredStores = AppData.beautyStores.findAll().filter {
            it.title.contains(query, ignoreCase = true) ||
                    it.brands.contains(query, ignoreCase = true)
        }
        adapter.updateStores(filteredStores)
    }
}
