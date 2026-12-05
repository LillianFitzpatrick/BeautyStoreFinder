package org.setu.beautystorefinder.models
import java.util.concurrent.atomic.AtomicLong
import timber.log.Timber
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.File

/**
 * Stores beauty store records in memory and persists them to a JSON file.
 *
 * AppData creates this store and provides access to it throughout the app.
 * AddEditActivity uses it to create and update stores.
 * StoreListActivity uses it to retrieve and delete stores.
 * MapListActivity uses the saved records to display store markers.
 *
 * Uses BeautyStoreModel to represent each store and Gson to
 * convert the list of stores to and from JSON.
 */
class BeautyStoreMemStore(private val file: File) {

    // Holds the beauty stores currently loaded into memory
    private val beautyStores = ArrayList<BeautyStoreModel>()

    // Generates a unique ID for each new beauty store
    // I didn't show the IDs visually in my View Stores, as I didn't want it to be viewed as a numbered list.
    private val lastId = AtomicLong(0L)

    // Configures the Gsont o format the saved JSON so it is easier to read.
    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    // Loads any previously saved stores when BeautyStoreMemStore is created.
    init {
        load()
    }

    /**
     * Reads saved beauty stores from the JSON file.
     * Called automatically by the init block when the store is created.
     */
    private fun load() {
        // If the file doesn't exist yet, start with an empty list.
        if (!file.exists()) return

        // Tells Gson to convert the JSON into a list of BeautyStoreModel objects.
        val type = object : TypeToken<ArrayList<BeautyStoreModel>>() {}.type

        val loaded: ArrayList<BeautyStoreModel> =
            gson.fromJson(file.readText(), type) ?: arrayListOf()

        // Replace the in-memory list with the stores loaded from the file.
        beautyStores.clear()
        beautyStores.addAll(loaded)
        //Continue generating IDs after the highest existing store ID.
        // This prevents new stores from reusing IDs after the app restarts.
        lastId.set(beautyStores.maxOfOrNull { it.id } ?: 0L)
    }

    /**
     * Saves the current list of stores to the JSON file.
     * Called after a store is created, updated or deleted.
     */

    private fun save() {
        // Ensure the directory exists before writing the JSON file.
        file.parentFile?.mkdirs()

        // Convert the list to JSON and write it to internal storage.
        file.writeText(gson.toJson(beautyStores))
    }





    // Returns all stores currently held in memory.
    // Used by the store list and map screens to access saved stores.

    fun findAll(): List<BeautyStoreModel> {
        return beautyStores
    }

    /**
     * Creates a new beauty store.
     * Used when the user saves a new store in AddEditActivity.
     */
    fun create(beautyStore : BeautyStoreModel) {
        // Calls validate() in BeautyStoreModel before saving
        beautyStore.validate()

        // Assign a unique ID, add the store to the list and save to JSON.
        beautyStore.id = lastId.incrementAndGet()
        beautyStores.add(beautyStore)
        save()

        Timber.d("Store created in memory, id=${beautyStore.id}")
    }

    /**
     * Finds an existing store by ID and updates its details.
     * Used when editing a saved store in AddEditActivity.
     * Returns true if the store was found and updated.
     */
    fun update(beautyStore: BeautyStoreModel): Boolean {

        beautyStore.validate()

    // findOne() retrieves the existing store using its unique ID
        val foundStore = findOne(beautyStore.id)
        return if (foundStore != null) {
            foundStore.title = beautyStore.title
            foundStore.description = beautyStore.description
            foundStore.x = beautyStore.x
            foundStore.y = beautyStore.y
            foundStore.category = beautyStore.category
            foundStore.brands = beautyStore.brands
            foundStore.address = beautyStore.address
            foundStore.website = beautyStore.website
            foundStore.imageUri = beautyStore.imageUri

            // Persist the updated information to the JSON file.
            save()


            Timber.d("Store updated in memory, id=${beautyStore.id}")


            true
        } else {
            false
        }
    }


    /**
     * Removes a store using its ID and returns whether deletion succeeded.
     * Called when the user deletes a store from StoreListActivity.
     */
    fun delete(id: Long): Boolean {
        val foundStore = findOne(id)
        return if (foundStore != null) {
            beautyStores.remove(foundStore)
            save()

            Timber.d("Store deleted from memory, id=$id")


            true
        } else {
            false
        }
    }

    // Finds a specific store by its ID, or returns null if it does not exist.
    // Called internally by update() and delete().
    fun findOne(id: Long): BeautyStoreModel? {
        return beautyStores.find { p -> p.id == id }
    }
}