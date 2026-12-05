package org.setu.beautystorefinder




import android.os.Bundle

import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.widget.Spinner
import android.widget.ArrayAdapter
import timber.log.Timber
import android.net.Uri
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent

import org.setu.beautystorefinder.models.BeautyStoreModel

/**
 * Handles adding new beauty stores and editing existing ones.
 *
 * Uses BeautyStoreModel to hold the store details and
 * AppData.beautyStores to create or update records in BeautyStoreMemStore.
 *
 * Connected to MapPickerActivity for selecting store coordinates
 * and Android's document picker for choosing store images.
 */
class AddEditActivity : AppCompatActivity() {

// references the input fields in activity_add_edit.xml
    private lateinit var titleInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var xInput: EditText
    private lateinit var yInput: EditText

    // spinner used for dropdown menu
    private lateinit var categorySpinner: Spinner

    private lateinit var brandsInput: EditText
    private lateinit var addressInput: EditText
    private lateinit var websiteInput: EditText

    // Holds the ID of an existing store if we are editing, or null when adding
    private var editingId: Long? = null

    // Stores coorindates returned from MapPickerActivity
    private var selectedLatitude: Double? = null
    private var selectedLongitude: Double? = null


    private lateinit var imagePreview: ImageView
    private var selectedImageUri: Uri? = null

    /**
     * Opens Android's document picker so users can choose an image.
     * The selected URI is stored and displayed in the image preview.
     */
    private val imagePicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri != null) {
                // Keep access to the document URI for later use, when supported.
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // Some providers may not grant persistable access.
                }

                selectedImageUri = uri
                imagePreview.setImageURI(uri)
            }
        }



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_add_edit)

        imagePreview = findViewById(R.id.imageViewAdd)

        findViewById<Button>(R.id.imagePickButton).setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        // Connect the XML form fields to their Kotlin variables
        titleInput =
            findViewById(R.id.titleInput)

        descriptionInput =
            findViewById(R.id.descriptionInput)

        xInput =
            findViewById(R.id.xInput)

        yInput =
            findViewById(R.id.yInput)

        /**
         * Receives coordinates from MapPickerActivity.
         * MapPickerActivity returns latitude and longitude using Intent extras.
         */

        val mapPicker =
            registerForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                if (result.resultCode == RESULT_OK) {
                    val data = result.data ?: return@registerForActivityResult
                    selectedLatitude = data.getDoubleExtra("latitude", 0.0)
                    selectedLongitude = data.getDoubleExtra("longitude", 0.0)

                    // Display the selected coordinates in the form fields
                    selectedLatitude?.let {
                        xInput.setText(it.toString())
                    }

                    selectedLongitude?.let {
                        yInput.setText(it.toString())
                    }
                }
            }

        // Opens MapPickerActivity to let the user select store coordinates.
        findViewById<Button>(R.id.buttonLoc).setOnClickListener {
            val intent = Intent(this, MapPickerActivity::class.java)


            val latitude = xInput.text.toString().toDoubleOrNull()
            val longitude = yInput.text.toString().toDoubleOrNull()

            // Pass existing coorindates to the map when both are valid numbers
            if(latitude !=null && longitude !=null){
                intent.putExtra("latitude", latitude)
                intent.putExtra("longitude", longitude)
            }


            mapPicker.launch(intent)
        }



        brandsInput = findViewById(R.id.brandsInput)
        addressInput = findViewById(R.id.addressInput)
        websiteInput = findViewById(R.id.websiteInput)

        // Populates the category dropdown using the options in strings.xml

        categorySpinner = findViewById(R.id.categorySpinner)
        ArrayAdapter.createFromResource(
            this,
            R.array.makeup_categories,
            android.R.layout.simple_spinner_item
        ).also {adapter ->
            adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )
            categorySpinner.adapter = adapter
        }

        val saveButton =
            findViewById<Button>(R.id.saveButton)

        val cancelButton =
            findViewById<Button>(R.id.cancelButton)

        // Checks if a store ID was passed to determine whether we are editing
        // StoreListActivity and MapListAtivity can open this form for editing
        editingId =
            intent.getLongExtra("id", -1L)
                .takeIf { it != -1L }

        if (editingId != null) {

            findViewById<TextView>(R.id.formTitle)
                .text = "Edit Store"

            // Loads the selected store's daved details into the form
            loadExistingStore(editingId!!)
        }

        // Calls saveStore() when the Save button is pressed
        saveButton.setOnClickListener {
            saveStore()
        }

        // Closes the form without saving changes when Cancel button is press
        cancelButton.setOnClickListener {
            finish()
        }
    }

    /**
     * Loads the selected store's details into the form for editing
     * Called from onCreate() when an existing store ID is supplied
     *
     * Uses AppData.beautyStores.findOne() to retrieve the record
     */
    private fun loadExistingStore(id: Long) {

        val store =
            AppData.beautyStores.findOne(id)

        if (store == null) {

            Toast.makeText(
                this,
                "Store not found",
                Toast.LENGTH_SHORT
            ).show()

            finish()
            return
        }

        // Populate the form fields with the selected store's saved info

        titleInput.setText(store.title)
        descriptionInput.setText(store.description)
        xInput.setText(store.x.toString())
        yInput.setText(store.y.toString())
        brandsInput.setText(store.brands)
        addressInput.setText(store.address)
        websiteInput.setText(store.website)


        //  Convert the saved image URI string back into Uri for preview
        selectedImageUri = store.imageUri?.let { Uri.parse(it) }

        if (selectedImageUri != null) {
            imagePreview.setImageURI(selectedImageUri)
        } else {
            imagePreview.setImageResource(android.R.drawable.ic_menu_gallery)
        }


        // Select the store's saved category in the dropdown
        val categories = resources.getStringArray(R.array.makeup_categories)

        val categoryPosition = categories.indexOf(store.category)

        if (categoryPosition >= 0) {
            categorySpinner.setSelection(categoryPosition)
        }

    }


    /**
     * Collects the form inputs and creates or updates a beauty store.
     * Called when the Save button is pressed.
     *
     * The store is saved through AppData.beautyStores, which uses
     * BeautyStoreMemStore to persist the changes to the JSON file.
     */
    private fun saveStore() {

        val title =
            titleInput.text.toString().trim()

        val description =
            descriptionInput.text.toString().trim()

        val category =
            categorySpinner.selectedItem.toString()

        val brands =
            brandsInput.text.toString().trim()

        val address =
            addressInput.text.toString().trim()

        val website =
            websiteInput.text.toString().trim()



        //Validate the required store name and coordinate inputs before saving

        if (title.isEmpty()) {
            titleInput.error = "Title is required"
            return
        }

        // toDoubleOrNull() avoids crashing if the user enters invalid text
        val x =
            xInput.text.toString().toDoubleOrNull()

        if (x == null) {
            xInput.error = "Enter a valid number"
            return
        }

        val y =
            yInput.text.toString().toDoubleOrNull()

        if (y == null) {
            yInput.error = "Enter a valid number"
            return
        }

        // Create a new store or update the existing store

        try{

        if (editingId == null) {

            val store = BeautyStoreModel(
                title = title,
                description = description,
                x = x,
                y = y,
                category = category,
                brands = brands,
                address = address,
                website = website,
                imageUri = selectedImageUri?.toString()

            )

            // create() assigns an ID, validates the model and saves it to JSON
            AppData.beautyStores.create(store)
            Timber.d("Created beauty store id=${store.id}, title=${store.title}")

            Toast.makeText(
                this,
                "Store created",
                Toast.LENGTH_SHORT
            ).show()

        } else {

            val store = BeautyStoreModel(
                id = editingId!!,
                title = title,
                description = description,
                x = x,
                y = y,
                category = category,
                brands = brands,
                address = address,
                website = website,
                imageUri = selectedImageUri?.toString()

            )

            // update() validates the model and saves changes to JSON
            AppData.beautyStores.update(store)
            Timber.d("Updated beauty store id=${store.id}, title=${store.title}")

            Toast.makeText(
                this,
                "Store updated",
                Toast.LENGTH_SHORT
            ).show()
        }
        } catch (e: IllegalArgumentException) {
            // Displays validation errors from BeautyStoreModel.validate()
            android.widget.Toast.makeText(
                this,
                e.message ?: "Please check the entered values.",
                android.widget.Toast.LENGTH_LONG
            ).show()
            return
        }

        // Return to the previous activity after saving
        finish()
    }
}
