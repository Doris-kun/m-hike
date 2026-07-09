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
import com.example.mhike.models.Observation;

/**
 * ObservationDetailActivity - xem chi tiet + Edit/Delete 1 observation
 * Nhan observationId tu ObservationListActivity qua Intent
 */
public class ObservationDetailActivity extends AppCompatActivity {

    public static final String EXTRA_OBSERVATION_ID = "observation_id";

    private TextView textViewContent, textViewTime, textViewComments;
    private Button buttonEdit, buttonDelete;

    private DatabaseHelper databaseHelper;
    private Observation currentObservation;
    private long observationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_observation_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseHelper = new DatabaseHelper(this);

        observationId = getIntent().getLongExtra(EXTRA_OBSERVATION_ID, -1);
        if (observationId == -1) {
            Toast.makeText(this, "Error: No observation ID", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bindViews();
        setupButtons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadObservationData();
    }

    private void bindViews() {
        textViewContent = findViewById(R.id.textViewObsDetailContent);
        textViewTime = findViewById(R.id.textViewObsDetailTime);
        textViewComments = findViewById(R.id.textViewObsDetailComments);
        buttonEdit = findViewById(R.id.buttonEditObs);
        buttonDelete = findViewById(R.id.buttonDeleteObs);
    }

    private void loadObservationData() {
        currentObservation = databaseHelper.getObservationById(observationId);
        if (currentObservation == null) {
            Toast.makeText(this, "Observation not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        textViewContent.setText(currentObservation.getObservation());
        textViewTime.setText(currentObservation.getTime());

        String comments = currentObservation.getComments();
        textViewComments.setText((comments == null || comments.isEmpty()) ? "(none)" : comments);
    }

    private void setupButtons() {
        // EDIT - mo AddObservationActivity o edit mode
        buttonEdit.setOnClickListener(v -> {
            Intent intent = new Intent(ObservationDetailActivity.this, AddObservationActivity.class);
            intent.putExtra(AddObservationActivity.EXTRA_HIKE_ID, currentObservation.getHikeId());
            intent.putExtra(AddObservationActivity.EXTRA_OBSERVATION_ID, observationId);
            startActivity(intent);
        });

        // DELETE - confirmation
        buttonDelete.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Observation")
                .setMessage("Are you sure you want to delete this observation?\n\n\"" +
                        currentObservation.getObservation() + "\"")
                .setPositiveButton("Delete", (dialog, which) -> deleteObservation())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteObservation() {
        int rows = databaseHelper.deleteObservation(observationId);
        if (rows > 0) {
            Toast.makeText(this, "Observation deleted", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show();
        }
    }
}