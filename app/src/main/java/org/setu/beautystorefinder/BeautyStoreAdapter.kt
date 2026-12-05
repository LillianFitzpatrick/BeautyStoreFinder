package org.setu.beautystorefinder



import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import org.setu.beautystorefinder.models.BeautyStoreModel
import timber.log.Timber
import android.net.Uri
import android.widget.ImageView

/**
 * Displays BeautyStoreModel objects in the RecyclerView
 * used by StoreListActivity
 *
 * Uses item_beauty_store.xml for the layout of each store card
 * Sends click and long-click events back to StoreListActivity
 * through the OnBeautyStoreListener interface
 */

class BeautyStoreAdapter(
    private var stores: List<BeautyStoreModel>,
    private val listener: OnBeautyStoreListener
) : RecyclerView.Adapter<BeautyStoreAdapter.StoreViewHolder>() {

    /**
     * Holds references to the UI elements within each store card
     * RecyclerView reuses ViewHolders instead of creating a new
     * view for every item when scrolling.
     */
    class StoreViewHolder (itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val storeImage: ImageView =
            itemView.findViewById(R.id.storeImage)


        val titleText: TextView =
            itemView.findViewById(R.id.titleText)

        val descriptionText: TextView =
            itemView.findViewById(R.id.descriptionText)

        val coordinatesText: TextView =
            itemView.findViewById(R.id.coordinatesText)

//        val editButton: Button =
//            itemView.findViewById(R.id.editButton)
//
//        val deleteButton: Button =
//            itemView.findViewById(R.id.deleteButton)
    }

    /**
     * Creates a new ViewHolder using item_beauty_store.xml
     * Called by RecyclerView when it needs a new store card
     */
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): StoreViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_beauty_store,
                parent,
                false
            )

        return StoreViewHolder(view)
    }

    /**
     * Displays a BeautyStoreModel's details in an existing ViewHolder
     * Called by RecyclerView when binding a store to a card
     */
    override fun onBindViewHolder(
        holder: StoreViewHolder,
        position: Int
    ) {

        // Get the store corresponding to this position in the list
        val store = stores[position]

        // Convert the saved image URI string into an Android Uri
        val imageUri = store.imageUri?.let { Uri.parse(it) }

        if (imageUri != null) {
            holder.storeImage.setImageURI(imageUri)
        } else {
            // Display a placeholder if no image was selected
            holder.storeImage.setImageResource(
                android.R.drawable.ic_menu_gallery
            )
        }


        // Display the store name without its internal ID

        holder.titleText.text =
            store.title

        // Displays the selected store's details in its card
        holder.descriptionText.text =
            //store.description
            "${store.description}\n" +
                    "Category: ${store.category}\n" +
                    "Brands: ${store.brands}\n" +
                    "Address: ${store.address}\n" +
                    "Website: ${store.website}"




        holder.coordinatesText.text =
            "X: ${store.x}, Y: ${store.y}"

        // Pass a normal click to StoreListActivity through OnBeautyStoreListener
        // StoreListActivity handles this by opening AddEditActivity
        holder.itemView.setOnClickListener {
            Timber.d("Clicked beauty store id=${store.id}, title=${store.title}")

            listener.onBeautyStoreClick(store)
        }

        // Pass a long press to StoreListActivity to show the delete dialog
        holder.itemView.setOnLongClickListener {
            Timber.d("Long pressed beauty store id=${store.id}, title=${store.title}")
            listener.onBeautyStoreLongClick(store)
        }
    }

    // Returns the number of stores currently displayed in the RecyclerView
    override fun getItemCount(): Int {
        return stores.size
    }

    /**
     * Updates the adapter's list and refreshes the RecyclerView.
     * Called by StoreListActivity.filterStores() when searching,
     * after deleting a store, or when returning from editing.
     */
    fun updateStores(newStores: List<BeautyStoreModel>) {
        stores = newStores
        notifyDataSetChanged()
    }
}
