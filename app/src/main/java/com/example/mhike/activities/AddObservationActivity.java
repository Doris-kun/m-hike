package com.example.mhike.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mhike.R;
import com.example.mhike.database.DatabaseHelper;
import com.example.mhike.models.Observation;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * AddObservationActivity - dung chung 2 muc dich:
 *   1. THEM observation moi (tu FAB + o ObservationListActivity)
 *   2. SUA observation (tu nut Edit o ObservationDetailActivity - lam sau)
 *
 * Phan biet qua 2 Extra:
 *   - EXTRA_HIKE_ID (bat buoc): id cua hike ma observation nay thuoc ve
 *   - EXTRA_OBSERVATION_ID (tuy chon): neu co, nghia la edit mode
 */
public class AddObservationActivity extends AppCompatActivity {

    public static final String EXTRA_HIKE_ID = "hike_id";
    public static final String EXTRA_OBSERVATION_ID = "observation_id";

    private EditText editTextObservation, editTextComments;
    private TextView textViewSelectedTime, textViewTitle;
    private Button buttonPickDate, buttonPickTime, buttonSave, buttonCancel;

    private DatabaseHelper databaseHelper;
    private Calendar selectedDateTime;
    private final SimpleDateFormat displayFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

    private long hikeId = -1;
    private long editObservationId = -1;
    private boolean isEditMode = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_observation);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseHelper = new DatabaseHelper(this);

        // Nhan hikeId (bat buoc)
        hikeId = getIntent().getLongExtra(EXTRA_HIKE_ID, -1);
        if (hikeId == -1) {
            Toast.makeText(this, "Error: No hike ID provided", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Kiem tra edit mode
        editObservationId = getIntent().getLongExtra(EXTRA_OBSERVATION_ID, -1);
        if (editObservationId != -1) {
            isEditMode = true;
        }

        // Khoi tao time mac dinh = current time
        selectedDateTime = Calendar.getInstance();

        bindViews();
        setupButtons();
        updateTimeDisplay();

        // Neu edit mode, load data
        if (isEditMode) {
            loadObservationForEdit();
        }
    }


    private void bindViews() {
        editTextObservation = findViewById(R.id.editTextObservation);
        editTextComments = findViewById(R.id.editTextComments);
        textViewSelectedTime = findViewById(R.id.textViewSelectedTime);
        textViewTitle = findViewById(R.id.textViewAddObsTitle);
        buttonPickDate = findViewById(R.id.buttonPickObsDate);
        buttonPickTime = findViewById(R.id.buttonPickObsTime);
        buttonSave = findViewById(R.id.buttonSaveObs);
        buttonCancel = findViewById(R.id.buttonCancelObs);
    }


    private void setupButtons() {
        // Chon ngay
        buttonPickDate.setOnClickListener(v -> {
            DatePickerDialog dialog = new DatePickerDialog(
                    AddObservationActivity.this,
                    (view, year, month, day) -> {
                        selectedDateTime.set(Calendar.YEAR, year);
                        selectedDateTime.set(Calendar.MONTH, month);
                        selectedDateTime.set(Calendar.DAY_OF_MONTH, day);
                        updateTimeDisplay();
                    },
                    selectedDateTime.get(Calendar.YEAR),
                    selectedDateTime.get(Calendar.MONTH),
                    selectedDateTime.get(Calendar.DAY_OF_MONTH)
            );
            dialog.show();
        });

        // Chon gio
        buttonPickTime.setOnClickListener(v -> {
            TimePickerDialog dialog = new TimePickerDialog(
                    AddObservationActivity.this,
                    (view, hour, minute) -> {
                        selectedDateTime.set(Calendar.HOUR_OF_DAY, hour);
                        selectedDateTime.set(Calendar.MINUTE, minute);
                        updateTimeDisplay();
                    },
                    selectedDateTime.get(Calendar.HOUR_OF_DAY),
                    selectedDateTime.get(Calendar.MINUTE),
                    true  // true = 24-hour format
            );
            dialog.show();
        });

        buttonSave.setOnClickListener(v -> validateAndSave());
        buttonCancel.setOnClickListener(v -> finish());
    }


    private void updateTimeDisplay() {
        textViewSelectedTime.setText("Time: " + displayFormat.format(selectedDateTime.getTime()));
    }


    private void loadObservationForEdit() {
        Observation obs = databaseHelper.getObservationById(editObservationId);
        if (obs == null) {
            Toast.makeText(this, "Observation not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        editTextObservation.setText(obs.getObservation());
        editTextComments.setText(obs.getComments());

        // Parse thoi gian tu string
        try {
            selectedDateTime.setTime(displayFormat.parse(obs.getTime()));
            updateTimeDisplay();
        } catch (Exception e) {
            // Neu parse loi, giu current time
        }

        textViewTitle.setText("Edit Observation");
        buttonSave.setText("Update");
    }


    private void validateAndSave() {
        String observation = editTextObservation.getText().toString().trim();
        String comments = editTextComments.getText().toString().trim();

        // Validate: observation la required
        if (TextUtils.isEmpty(observation)) {
            editTextObservation.setError("Observation is required");
            Toast.makeText(this, "Please enter observation", Toast.LENGTH_SHORT).show();
            return;
        }

        String timeStr = displayFormat.format(selectedDateTime.getTime());

        // Hien confirmation dialog
        StringBuilder message = new StringBuilder();
        message.append("Observation: ").append(observation).append("\n\n");
        message.append("Time: ").append(timeStr).append("\n");
        if (!TextUtils.isEmpty(comments)) {
            message.append("Comments: ").append(comments);
        }

        String title = isEditMode ? "Confirm Update" : "Confirm Observation";
        String positiveText = isEditMode ? "Update" : "Save";

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message.toString())
                .setPositiveButton(positiveText, (dialog, which) -> saveObservation(observation, timeStr, comments))
                .setNegativeButton("Edit", null)
                .show();
    }


    private void saveObservation(String observation, String timeStr, String comments) {
        if (isEditMode) {
            // UPDATE
            Observation obs = new Observation(hikeId, observation, timeStr, comments);
            obs.setId(editObservationId);
            int rows = databaseHelper.updateObservation(obs);
            if (rows > 0) {
                Toast.makeText(this, "Observation updated", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update", Toast.LENGTH_SHORT).show();
            }
        } else {
            // INSERT
            Observation obs = new Observation(hikeId, observation, timeStr, comments);
            long id = databaseHelper.insertObservation(obs);
            if (id != -1) {
                Toast.makeText(this, "Observation saved! ID: " + id, Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to save", Toast.LENGTH_SHORT).show();
            }
        }
    }
}