package com.example.listycitylab3;

import android.os.Bundle;
import android.util.Log;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity
        implements AddCityFragment.AddCityDialogListener {

    private ArrayList<City> dataList;
    private ListView cityList;
    private CityArrayAdapter cityAdapter;

    // Firestore objects
    private FirebaseFirestore db;
    private CollectionReference citiesRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Initialize Firestore
        db = FirebaseFirestore.getInstance();
        citiesRef = db.collection("cities");

        // 2. Setup ListView
        dataList = new ArrayList<>();
        cityList = findViewById(R.id.city_list);
        cityAdapter = new CityArrayAdapter(this, dataList);
        cityList.setAdapter(cityAdapter);

        // 3. Snapshot Listener: Keeps UI in sync with the database
        // This is what makes the app "Persist" after a restart.
        citiesRef.addSnapshotListener((querySnapshots, error) -> {
            if (error != null) {
                Log.e("Firestore", "Listen failed.", error);
                return;
            }
            if (querySnapshots != null) {
                dataList.clear();
                for (QueryDocumentSnapshot doc : querySnapshots) {
                    String cityName = doc.getId();
                    String provinceName = doc.getString("province");
                    dataList.add(new City(cityName, provinceName));
                }
                cityAdapter.notifyDataSetChanged();
            }
        });

        // 4. Floating Action Button to show Add Dialog
        FloatingActionButton fab = findViewById(R.id.button_add_city);
        fab.setOnClickListener(v -> {
            new AddCityFragment().show(getSupportFragmentManager(), "Add City");
        });

        // 5. Short Click to Edit
        cityList.setOnItemClickListener((parent, view, position, id) -> {
            City city = dataList.get(position);
            AddCityFragment fragment = new AddCityFragment();
            fragment.setCityToEdit(city);
            fragment.show(getSupportFragmentManager(), "Edit City");
        });

        // 6. LONG CLICK TO DELETE (The Lab 5 Task)
        // Holding down on a city deletes it from the database forever.
        cityList.setOnItemLongClickListener((parent, view, position, id) -> {
            City cityToDelete = dataList.get(position);

            // Delete the document by name
            citiesRef.document(cityToDelete.getName())
                    .delete()
                    .addOnSuccessListener(aVoid -> Log.d("Firestore", "Deleted city"))
                    .addOnFailureListener(e -> Log.e("Firestore", "Error deleting", e));

            return true;
        });
    }

    /**
     * Sends the new city to Firestore
     */
    @Override
    public void addCity(City city) {
        HashMap<String, String> data = new HashMap<>();
        data.put("province", city.getProvince());

        citiesRef.document(city.getName()).set(data);
    }

    /**
     * Updates an existing city in Firestore
     */
    @Override
    public void editCity(City city) {
        HashMap<String, String> data = new HashMap<>();
        data.put("province", city.getProvince());

        citiesRef.document(city.getName()).set(data);
    }
}