package com.example.mhike.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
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
import com.example.mhike.adapters.ObservationAdapter;
import com.example.mhike.database.DatabaseHelper;
import com.example.mhike.models.Hike;
import com.example.mhike.models.Observation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * ObservationListActivity - man hinh list observations cua 1 hike
 *
 * Nhan hikeId tu HikeDetailActivity qua Intent.
 * Load tat ca observations cua hike do -> hien qua RecyclerView.
 * FAB "+" -> mo AddObservationActivity (buoc 4.4).
 * Click 1 observation -> mo ObservationDetailActivity (buoc 4.6).
 */
public class ObservationListActivity extends AppCompatActivity implements ObservationAdapter.OnObservationClickListener {

    public static final String EXTRA_HIKE_ID = "hike_id";

    private RecyclerView recyclerView;
    private TextView textViewEmpty;
    private FloatingActionButton fabAddObservation;
    private Toolbar toolbar;

    private DatabaseHelper databaseHelper;
    private ObservationAdapter observationAdapter;
    private List<Observation> observationList;
    private long hikeId;
    private Hike currentHike;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_observation_list);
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

        // Load hike de lay ten cho toolbar
        currentHike = databaseHelper.getHikeById(hikeId);
        if (currentHike == null) {
            Toast.makeText(this, "Hike not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        bindViews();
        setupToolbar();
        setupRecyclerView();
        setupFab();
    }


    @Override
    protected void onResume() {
        super.onResume();
        loadObservations();  // reload moi khi Activity xuat hien lai
    }


    private void bindViews() {
        recyclerView = findViewById(R.id.recyclerViewObservations);
        textViewEmpty = findViewById(R.id.textViewObservationEmpty);
        fabAddObservation = findViewById(R.id.fabAddObservation);
        toolbar = findViewById(R.id.toolbarObservation);
    }


    private void setupToolbar() {
        setSupportActionBar(toolbar);
        // Hien ten hike o toolbar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Observations - " + currentHike.getName());
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);  // hien mui ten back
        }
    }


    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        observationList = databaseHelper.getObservationsByHikeId(hikeId);
        observationAdapter = new ObservationAdapter(observationList, this);
        recyclerView.setAdapter(observationAdapter);
    }


    private void setupFab() {
        fabAddObservation.setOnClickListener(v -> {
            Intent intent = new Intent(ObservationListActivity.this, AddObservationActivity.class);
            intent.putExtra(AddObservationActivity.EXTRA_HIKE_ID, hikeId);
            startActivity(intent);
        });
    }


    private void loadObservations() {
        observationList = databaseHelper.getObservationsByHikeId(hikeId);
        observationAdapter.updateData(observationList);

        // Empty state
        if (observationList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            textViewEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            textViewEmpty.setVisibility(View.GONE);
        }
    }


    /**
     * Duoc goi khi user bam vao 1 observation trong list.
     * Se mo ObservationDetailActivity (lam o buoc 4.6).
     */
    @Override
    public void onObservationClick(Observation observation) {
        Intent intent = new Intent(ObservationListActivity.this, ObservationDetailActivity.class);
        intent.putExtra(ObservationDetailActivity.EXTRA_OBSERVATION_ID, observation.getId());
        startActivity(intent);
    }

    /**
     * Xu ly nut back (mui ten) tren toolbar.
     */
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}