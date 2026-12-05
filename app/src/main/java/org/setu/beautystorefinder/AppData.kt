package org.setu.beautystorefinder

import android.content.Context
import org.setu.beautystorefinder.models.BeautyStoreMemStore
import java.io.File

/**
 * Shared object that provides access to the same beauty store records
 * throughout the application.
 *
 * Uses BeautyStoreMemStore to manage the stores and JSON persistence.
 * Activities access the shared store using AppData.beautyStores.
 */
object AppData {

    // Holds the shared BeautyStoreMemStore instance.
    // private set prevents other classes from replacing it directly.
    lateinit var beautyStores: BeautyStoreMemStore
        private set

    fun initialize(context: Context) {
        // Creates a reference to the JSON file in the apps internal files directory.
        val file = File(
            context.filesDir,
            "beauty_store_list.json"
        )

        //Creates the storage object, which calls load() to read saved stores.
        beautyStores = BeautyStoreMemStore(file)
    }
}