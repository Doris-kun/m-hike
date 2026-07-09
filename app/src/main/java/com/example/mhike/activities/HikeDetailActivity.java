package com.example.mhike.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mhike.R;
import com.example.mhike.database.DatabaseHelper;
import com.example.mhike.models.Hike;

/**
 * HikeDetailActivity - hien thi chi tiet 1 hike + cho phep Edit/Delete
 * Nhan hikeId tu Intent do MainActivity truyen sang
 */
public class HikeDetailActivity extends AppCompatActivity {

    // Key de truyen hikeId qua Intent
    public static final String EXTRA_HIKE_ID = "hike_id";

    private TextView textViewName, textViewLocation, textViewDate,
            textViewParking, textViewLength, textViewDifficulty,
            textViewDescription, textViewWeather, textViewElevation;
    private Button buttonEdit, buttonDelete, buttonObservations;

    private DatabaseHelper databaseHelper;
    private Hike currentHike;
    private long hikeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_hike_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseHelper = new DatabaseHelper(this);

        // Nhan hikeId tu Intent
        hikeId = getIntent().getLongExtra(EXTRA_HIKE_ID, -1);
        if (hikeId == -1) {
            Toast.makeText(this, "Error: No hike ID provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bindViews();
        setupButtons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHikeData();  // reload moi khi quay lai (sau khi Edit)
    }

    private void bindViews() {
        textViewName = findViewById(R.id.textViewDetailName);
        textViewLocation = findViewById(R.id.textViewDetailLocation);
        textViewDate = findViewById(R.id.textViewDetailDate);
        textViewParking = findViewById(R.id.textViewDetailParking);
        textViewLength = findViewById(R.id.textViewDetailLength);
        textViewDifficulty = findViewById(R.id.textViewDetailDifficulty);
        textViewDescription = findViewById(R.id.textViewDetailDescription);
        textViewWeather = findViewById(R.id.textViewDetailWeather);
        textViewElevation = findViewById(R.id.textViewDetailElevation);

        buttonEdit = findViewById(R.id.buttonEditHike);
        buttonDelete = findViewById(R.id.buttonDeleteHike);
        buttonObservations = findViewById(R.id.buttonObservations);
    }

    private void loadHikeData() {
        currentHike = databaseHelper.getHikeById(hikeId);
        if (currentHike == null) {
            Toast.makeText(this, "Hike not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        textViewName.setText(currentHike.getName());
        textViewLocation.setText(currentHike.getLocation());
        textViewDate.setText(currentHike.getDate());
        textViewParking.setText(currentHike.isParking() ? "Yes" : "No");
        textViewLength.setText(currentHike.getLength() + " km");
        textViewDifficulty.setText(currentHike.getDifficulty());

        String desc = currentHike.getDescription();
        textViewDescription.setText((desc == null || desc.isEmpty()) ? "(none)" : desc);

        String weather = currentHike.getWeather();
        textViewWeather.setText((weather == null || weather.isEmpty()) ? "(none)" : weather);

        int elev = currentHike.getElevationGain();
        textViewElevation.setText(elev > 0 ? (elev + " m") : "(none)");
    }

    private void setupButtons() {
        buttonEdit.setOnClickListener(v -> {
            Intent intent = new Intent(HikeDetailActivity.this, AddHikeActivity.class);
            intent.putExtra(AddHikeActivity.EXTRA_HIKE_ID, hikeId);
            startActivity(intent);
        });

        buttonDelete.setOnClickListener(v -> showDeleteConfirmation());

        buttonObservations.setOnClickListener(v -> {
            Intent intent = new Intent(HikeDetailActivity.this, ObservationListActivity.class);
            intent.putExtra(ObservationListActivity.EXTRA_HIKE_ID, hikeId);
            startActivity(intent);
        });
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Hike")
                .setMessage("Are you sure you want to delete \"" + currentHike.getName() +
                        "\"?\n\nAll observations of this hike will also be deleted.")
                .setPositiveButton("Delete", (dialog, which) -> deleteHike())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteHike() {
        int rows = databaseHelper.deleteHike(hikeId);
        if (rows > 0) {
            Toast.makeText(this, "Hike deleted", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show();
        }
    }
}