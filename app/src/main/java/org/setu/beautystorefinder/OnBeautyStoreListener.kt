package org.setu.beautystorefinder
import org.setu.beautystorefinder.models.BeautyStoreModel

interface OnBeautyStoreListener {

    /**
     * Interface used to handle user interactions with beauty stores
     * displayed in the RecyclerView
     *
     * BeautyStoreAdapter calls these methods when a store is
     * clicked or long pressed
     * StoreListActivity implements the interface to decide
     * whether to edit or delete the selected store
     */

    // Called by BeautyStoreAdapter when the user taps a store card
    // StoreListActivity handles this by opening AddEditActivity
    fun onBeautyStoreClick(store: BeautyStoreModel)

    // Called when the user long presses a store card
    // StoreListActivity handles this by showing a delete confirmation dialog
    // Returns a Boolean to indicate whether the long press was handled
    fun onBeautyStoreLongClick(store: BeautyStoreModel): Boolean

}
