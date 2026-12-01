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
        adapter = BeautyStoreAdapter(
            stores = AppData.beautyStores.findAll(),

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


        recyclerView.layoutManager =
            LinearLayoutManager(this)

        recyclerView.adapter = adapter

        //Search - Updated the displayed stores as the user types in the search bar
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

        returnButton.setOnClickListener {
            finish()

//            startActivity(
//                Intent(this, MainActivity::class.java)
//            )
        }
    }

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

    // Passes the selected store ID to the Add/Edit Screen
    private fun editStore(store: BeautyStoreModel) {

        Timber.d("Editing beauty store id=${store.id}, title=${store.title}")



        val intent =
            Intent(this, AddEditActivity::class.java)

        intent.putExtra("id", store.id)

        startActivity(intent)
    }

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

    // Filter stores by name or (||) beauty brand, ignoring uppercase/lowercase
    private fun filterStores(query: String){
        val filteredStores = AppData.beautyStores.findAll().filter {
            it.title.contains(query, ignoreCase = true) ||
                    it.brands.contains(query, ignoreCase = true)
        }
        adapter.updateStores(filteredStores)
    }
}
