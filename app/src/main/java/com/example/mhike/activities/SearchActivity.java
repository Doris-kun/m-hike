package com.example.mhike.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.mhike.R;
import com.example.mhike.adapters.HikeAdapter;
import com.example.mhike.database.DatabaseHelper;
import com.example.mhike.models.Hike;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * SearchActivity - man hinh tim kiem hike
 *
 * 2 che do:
 *   1. BASIC: chi tim theo ten (searchHikesByName)
 *   2. ADVANCED: tim theo ten + location + min length + date (searchHikesAdvanced)
 *
 * Nut "Show Advanced Search" toggle hien/an cac field advanced.
 * Ket qua hien qua RecyclerView (dung lai HikeAdapter co san!).
 * Click 1 result -> mo HikeDetailActivity (dung lai luong cu).
 */
public class SearchActivity extends AppCompatActivity implements HikeAdapter.OnHikeClickListener {

    private Toolbar toolbar;
    private EditText editTextName, editTextLocation, editTextMinLength;
    private Button buttonToggleAdvanced, buttonPickDate, buttonSearch, buttonClearFilters;
    private TextView textViewDate, textViewResultsHeader, textViewNoResults;
    private LinearLayout layoutAdvanced;
    private RecyclerView recyclerView;

    private DatabaseHelper databaseHelper;
    private HikeAdapter hikeAdapter;
    private List<Hike> resultList;

    private String selectedDate = "";
    private boolean isAdvancedShown = false;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseHelper = new DatabaseHelper(this);

        bindViews();
        setupToolbar();
        setupRecyclerView();
        setupButtons();
    }


    private void bindViews() {
        toolbar = findViewById(R.id.toolbarSearch);
        editTextName = findViewById(R.id.editTextSearchName);
        editTextLocation = findViewById(R.id.editTextSearchLocation);
        editTextMinLength = findViewById(R.id.editTextSearchMinLength);
        buttonToggleAdvanced = findViewById(R.id.buttonToggleAdvanced);
        buttonPickDate = findViewById(R.id.buttonSearchPickDate);
        buttonSearch = findViewById(R.id.buttonSearch);
        buttonClearFilters = findViewById(R.id.buttonClearFilters);
        textViewDate = findViewById(R.id.textViewSearchDate);
        textViewResultsHeader = findViewById(R.id.textViewResultsHeader);
        textViewNoResults = findViewById(R.id.textViewNoResults);
        layoutAdvanced = findViewById(R.id.layoutAdvancedSearch);
        recyclerView = findViewById(R.id.recyclerViewSearchResults);
    }


    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }


    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        resultList = new ArrayList<>();
        hikeAdapter = new HikeAdapter(resultList, this);
        recyclerView.setAdapter(hikeAdapter);
    }


    private void setupButtons() {
        // Toggle advanced section
        buttonToggleAdvanced.setOnClickListener(v -> {
            isAdvancedShown = !isAdvancedShown;
            if (isAdvancedShown) {
                layoutAdvanced.setVisibility(View.VISIBLE);
                buttonToggleAdvanced.setText("Hide Advanced Search");
            } else {
                layoutAdvanced.setVisibility(View.GONE);
                buttonToggleAdvanced.setText("Show Advanced Search");
            }
        });

        // Pick date
        buttonPickDate.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            DatePickerDialog dialog = new DatePickerDialog(SearchActivity.this,
                    (view, year, month, day) -> {
                        Calendar chosen = Calendar.getInstance();
                        chosen.set(year, month, day);
                        selectedDate = dateFormat.format(chosen.getTime());
                        textViewDate.setText("Date: " + selectedDate);
                    },
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.MONTH),
                    cal.get(Calendar.DAY_OF_MONTH));
            dialog.show();
        });

        // Search
        buttonSearch.setOnClickListener(v -> performSearch());

        // Clear
        buttonClearFilters.setOnClickListener(v -> clearFilters());
    }


    private void performSearch() {
        String name = editTextName.getText().toString().trim();
        String location = editTextLocation.getText().toString().trim();
        String minLengthStr = editTextMinLength.getText().toString().trim();

        List<Hike> results;

        if (isAdvancedShown) {
            // ADVANCED SEARCH - co the ket hop nhieu tieu chi
            Double minLength = null;
            if (!TextUtils.isEmpty(minLengthStr)) {
                try {
                    minLength = Double.parseDouble(minLengthStr);
                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Invalid min length", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
            results = databaseHelper.searchHikesAdvanced(
                    name.isEmpty() ? null : name,
                    location.isEmpty() ? null : location,
                    minLength,
                    selectedDate.isEmpty() ? null : selectedDate
            );
        } else {
            // BASIC SEARCH - chi theo ten
            if (TextUtils.isEmpty(name)) {
                Toast.makeText(this, "Please enter a name to search", Toast.LENGTH_SHORT).show();
                return;
            }
            results = databaseHelper.searchHikesByName(name);
        }

        showResults(results);
    }


    private void showResults(List<Hike> results) {
        resultList = results;
        hikeAdapter.updateData(resultList);

        textViewResultsHeader.setText("Search Results: " + results.size() + " hike(s) found");

        if (results.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            textViewNoResults.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            textViewNoResults.setVisibility(View.GONE);
        }
    }


    private void clearFilters() {
        editTextName.setText("");
        editTextLocation.setText("");
        editTextMinLength.setText("");
        selectedDate = "";
        textViewDate.setText("Any date");
        resultList.clear();
        hikeAdapter.updateData(resultList);
        textViewResultsHeader.setText("Search Results");
        recyclerView.setVisibility(View.VISIBLE);
        textViewNoResults.setVisibility(View.GONE);
    }


    @Override
    public void onHikeClick(Hike hike) {
        // Click 1 result -> mo HikeDetailActivity (dung lai code cu)
        Intent intent = new Intent(SearchActivity.this, HikeDetailActivity.class);
        intent.putExtra(HikeDetailActivity.EXTRA_HIKE_ID, hike.getId());
        startActivity(intent);
    }


    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}