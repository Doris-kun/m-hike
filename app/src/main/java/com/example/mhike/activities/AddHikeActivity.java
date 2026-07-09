package com.example.mhike.activities;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mhike.R;
import com.example.mhike.database.DatabaseHelper;
import com.example.mhike.models.Hike;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * AddHikeActivity - dung chung 2 muc dich:
 *   1. THEM hike moi (tu FAB + o MainActivity)
 *   2. SUA hike co san (tu nut Edit o HikeDetailActivity)
 * Phan biet qua Intent extra EXTRA_HIKE_ID:
 *   - Neu extra = -1 -> mode ADD MOI
 *   - Neu extra > 0 -> mode EDIT (load data theo id, update khi save)
 */
public class AddHikeActivity extends AppCompatActivity {

    public static final String EXTRA_HIKE_ID = "hike_id";

    private EditText editTextName, editTextLocation, editTextLength,
            editTextDescription, editTextWeather, editTextElevation;
    private Button buttonPickDate, buttonSave, buttonCancel;
    private TextView textViewSelectedDate;
    private RadioGroup radioGroupParking;
    private Spinner spinnerDifficulty;

    private String selectedDate = "";
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    // Bien phan biet Add hay Edit
    private long editHikeId = -1;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_hike);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        bindViews();
        setupSpinner();
        setupDatePicker();
        setupButtons();

        // Kiem tra edit mode
        editHikeId = getIntent().getLongExtra(EXTRA_HIKE_ID, -1);
        if (editHikeId != -1) {
            isEditMode = true;
            loadHikeForEdit();
        }
    }

    private void bindViews() {
        editTextName = findViewById(R.id.editTextName);
        editTextLocation = findViewById(R.id.editTextLocation);
        editTextLength = findViewById(R.id.editTextLength);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextWeather = findViewById(R.id.editTextWeather);
        editTextElevation = findViewById(R.id.editTextElevation);
        buttonPickDate = findViewById(R.id.buttonPickDate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonCancel = findViewById(R.id.buttonCancel);
        textViewSelectedDate = findViewById(R.id.textViewSelectedDate);
        radioGroupParking = findViewById(R.id.radioGroupParking);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);
    }

    private void setupSpinner() {
        String[] difficulties = {"Easy", "Medium", "Hard"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, difficulties);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDifficulty.setAdapter(adapter);
    }

    private void setupDatePicker() {
        buttonPickDate.setOnClickListener(v -> {
            final Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    AddHikeActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        Calendar chosen = Calendar.getInstance();
                        chosen.set(selectedYear, selectedMonth, selectedDay);
                        selectedDate = dateFormat.format(chosen.getTime());
                        textViewSelectedDate.setText("Date: " + selectedDate);
                    },
                    year, month, day);
            datePickerDialog.show();
        });
    }

    private void setupButtons() {
        buttonSave.setOnClickListener(v -> validateAndConfirm());
        buttonCancel.setOnClickListener(v -> finish());
    }

    /**
     * Load data hien tai vao form (khi o edit mode)
     */
    private void loadHikeForEdit() {
        DatabaseHelper db = new DatabaseHelper(this);
        Hike hike = db.getHikeById(editHikeId);
        if (hike == null) {
            Toast.makeText(this, "Hike not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        editTextName.setText(hike.getName());
        editTextLocation.setText(hike.getLocation());
        editTextLength.setText(String.valueOf(hike.getLength()));
        editTextDescription.setText(hike.getDescription());
        editTextWeather.setText(hike.getWeather());
        if (hike.getElevationGain() > 0) {
            editTextElevation.setText(String.valueOf(hike.getElevationGain()));
        }

        selectedDate = hike.getDate();
        textViewSelectedDate.setText("Date: " + selectedDate);

        if (hike.isParking()) {
            radioGroupParking.check(R.id.radioParkingYes);
        } else {
            radioGroupParking.check(R.id.radioParkingNo);
        }

        String[] difficulties = {"Easy", "Medium", "Hard"};
        for (int i = 0; i < difficulties.length; i++) {
            if (difficulties[i].equals(hike.getDifficulty())) {
                spinnerDifficulty.setSelection(i);
                break;
            }
        }

        buttonSave.setText("Update");
    }

    private void validateAndConfirm() {
        String name = editTextName.getText().toString().trim();
        String location = editTextLocation.getText().toString().trim();
        String lengthStr = editTextLength.getText().toString().trim();

        boolean valid = true;

        if (TextUtils.isEmpty(name)) { editTextName.setError("Name is required"); valid = false; }
        if (TextUtils.isEmpty(location)) { editTextLocation.setError("Location is required"); valid = false; }
        if (TextUtils.isEmpty(selectedDate)) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show();
            valid = false;
        }
        int parkingId = radioGroupParking.getCheckedRadioButtonId();
        if (parkingId == -1) {
            Toast.makeText(this, "Please select parking availability", Toast.LENGTH_SHORT).show();
            valid = false;
        }

        double length = 0;
        if (TextUtils.isEmpty(lengthStr)) {
            editTextLength.setError("Length is required"); valid = false;
        } else {
            try {
                length = Double.parseDouble(lengthStr);
                if (length <= 0) { editTextLength.setError("Length must be > 0"); valid = false; }
            } catch (NumberFormatException e) {
                editTextLength.setError("Invalid number"); valid = false;
            }
        }

        if (!valid) {
            Toast.makeText(this, "Please fix the errors above", Toast.LENGTH_SHORT).show();
            return;
        }

        showConfirmationDialog(name, location, length, parkingId);
    }

    private void showConfirmationDialog(String name, String location, double length, int parkingId) {
        boolean parking = (parkingId == R.id.radioParkingYes);
        String difficulty = spinnerDifficulty.getSelectedItem().toString();
        String description = editTextDescription.getText().toString().trim();
        String weather = editTextWeather.getText().toString().trim();

        String elevationStr = editTextElevation.getText().toString().trim();
        int elevation = 0;
        if (!TextUtils.isEmpty(elevationStr)) {
            try { elevation = Integer.parseInt(elevationStr); } catch (NumberFormatException e) { elevation = 0; }
        }

        StringBuilder message = new StringBuilder();
        message.append("Name: ").append(name).append("\n");
        message.append("Location: ").append(location).append("\n");
        message.append("Date: ").append(selectedDate).append("\n");
        message.append("Parking: ").append(parking ? "Yes" : "No").append("\n");
        message.append("Length: ").append(length).append(" km\n");
        message.append("Difficulty: ").append(difficulty).append("\n");
        if (!TextUtils.isEmpty(description)) message.append("Description: ").append(description).append("\n");
        if (!TextUtils.isEmpty(weather)) message.append("Weather: ").append(weather).append("\n");
        if (elevation > 0) message.append("Elevation: ").append(elevation).append(" m\n");

        Hike hike = new Hike(name, location, selectedDate, parking, length,
                difficulty, description, weather, elevation);

        String title = isEditMode ? "Confirm Update" : "Confirm Hike Details";
        String positiveText = isEditMode ? "Update" : "Save";

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message.toString())
                .setPositiveButton(positiveText, (dialog, which) -> saveHike(hike))
                .setNegativeButton("Edit", (dialog, which) -> dialog.dismiss())
                .show();
    }

    private void saveHike(Hike hike) {
        DatabaseHelper db = new DatabaseHelper(this);

        if (isEditMode) {
            hike.setId(editHikeId);
            int rows = db.updateHike(hike);
            if (rows > 0) {
                Toast.makeText(this, "Hike updated successfully", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update hike", Toast.LENGTH_LONG).show();
            }
        } else {
            long id = db.insertHike(hike);
            if (id != -1) {
                Toast.makeText(this, "Hike saved successfully! ID: " + id, Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to save hike", Toast.LENGTH_LONG).show();
            }
        }
    }
}