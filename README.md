# BeautyStoreFinder
Developed by Lillian Fitzpatrick (20102189).

BeautyStoreFinder is an Android application developed in Kotlin for organising and managing favourite beauty, makeup and skincare stores. The application allows users to save store information, select images, record geographical coordinates and view saved stores on an interactive map.

## Features

- Add, view, edit and delete beauty stores.
- Search saved stores by store name or beauty brand.
- Select store categories using a dropdown menu.
- Record store descriptions, beauty brands, addresses, website URLs and geographical coordinates.
- Select and display store images using Android's document picker.
- Select store locations using an interactive OpenStreetMap Map Picker.
- View saved beauty stores as markers on an OpenStreetMap map.
- Select map markers to display store details, images and an option to edit the selected store.
- Centre and zoom the map on selected store locations.
- Validate required fields and geographical coordinates before saving.
- Save and retrieve beauty store records using Gson and JSON file persistence.
- Switch between Cream & Pink light mode and Burgundy & Rose night mode, with the selected preference remembered between app launches.
- Display a custom splash screen when launching the application.
- Navigate between screens using a CardView-based home menu.

## Technologies Used

- Kotlin
- Android Studio
- XML layouts, ContraintLayout and Material3 DayNight themes
- RecyclerView, CardView, Spinner and SearchView
- OSMDroid and OpenStreetMap
- Gson for JSON serialisation and deserialisation
- Android internal file storage
- AndroidX SplashScreen API
- SharedPreferences for theme preferences
- Timber for debug logging
- Git and GitHub

## How to Run

1. Clone this repository.
2. Open the project in Android Studio. 
3. Allow Gradle to sync. 
4. Run the app on an Android Emulator or compatible Android Device.
5. Use the home menu to add stores, view saved stores, or explore their locations on the map.

## Data Storage
BeautyStoreFinder uses Gson and JSON file persistence to retain saved beauty-store records.

Store information is managed through BeautyStoreMemStore, which maintains an in-memory list of BeautyStoreModel objects. Gson converts this list into JSON and saves it to beauty_store_list.json in the application's private internal storage.

When the application starts, the saved JSON file is read and converted back into beauty-store objects.

Changes are saved whenever a store is created, updated or deleted, allowing records to persist after the application is closed and reopened.

Selected store images are referenced using their Android document URIs rather than storing the image files directly in JSON.

## Application Structure
- MainActivity.kt — Main menu navigation, night mode preferences and splash screen initialisation.
- AddEditActivity.kt — Adding and editing store details, selecting images and choosing map coordinates.
- StoreListActivity.kt — Displaying, searching, editing and deleting saved stores.
- BeautyStoreAdapter.kt — Displaying beauty-store records in RecyclerView cards.
- OnBeautyStoreListener.kt — Handling store click and long-press events.
- MapPickerActivity.kt — Selecting geographical coordinates using OpenStreetMap.
- MapListActivity.kt — Displaying saved stores as interactive map markers.
- BeautyStoreModel.kt — Data class representing store details and validation.
- BeautyStoreMemStore.kt — CRUD operations and Gson/JSON persistence.
- AppData.kt — Shared access to the application's beauty-store records.

## Development
GitHub issues, feature branches and pull requests were used to organise and track development throughout the assignment.

Tagged GitHub releases were created to document the implementation of new features and development milestones.

## References
- SETU Mobile App Development lecture Notes and lab materials.

- https://developer.android.com/develop/ui/views/layout/recyclerview
- https://developer.android.com/develop/ui/views/layout/cardview
- https://developer.android.com/develop/ui/views/components/spinner
- https://developer.android.com/develop/ui/views/search/search-dialog
- https://developer.android.com/training/basics/intents/result
- https://developer.android.com/guide/topics/providers/document-provider
- https://developer.android.com/develop/ui/views/launch/splash-screen
- https://developer.android.com/develop/ui/views/theming/darktheme
- https://developer.android.com/develop/ui/views/components/dialogs
- https://github.com/osmdroid/osmdroid
- https://github.com/google/gson
- https://github.com/JakeWharton/timber
- https://fonts.google.com/icons


## AI Usage
AI was used alongside SETU lecture materials, lab exercises and official documentation, to assist with implementing features beyond those covered directly in the labs, including aspects of the applications search functionality (CA1), UI customisation, night mode and splash screen. It also assisted with troubleshooting errors.

All functionality was reviewed and tested during development.







