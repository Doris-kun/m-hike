package com.example.mhike;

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

import com.example.mhike.activities.AddHikeActivity;
import com.example.mhike.activities.HikeDetailActivity;
import com.example.mhike.adapters.HikeAdapter;
import com.example.mhike.database.DatabaseHelper;
import com.example.mhike.models.Hike;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * MainActivity - man hinh chinh cua app M-Hike
 *
 * Chuc nang:
 * - Hien thi danh sach tat ca hike tu SQLite database qua RecyclerView
 * - FAB "+" o goc phai duoi de them hike moi
 * - Click 1 hike -> mo man hinh chi tiet (se lam sau)
 * - Empty state "No hikes yet" khi list rong
 *
 * MainActivity implement HikeAdapter.OnHikeClickListener
 * de nhan su kien khi user bam vao 1 hike trong list.
 */
public class MainActivity extends AppCompatActivity implements HikeAdapter.OnHikeClickListener {

    // ==================== KHAI BAO VIEW ====================
    private RecyclerView recyclerView;
    private TextView textViewEmpty;
    private FloatingActionButton fabAddHike;

    // ==================== DATA & ADAPTER ====================
    private DatabaseHelper databaseHelper;
    private HikeAdapter hikeAdapter;
    private List<Hike> hikeList;


    // ==================== ONCREATE ====================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Setup Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Bind cac view
        recyclerView = findViewById(R.id.recyclerViewHikes);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        fabAddHike = findViewById(R.id.fabAddHike);

        // Setup database
        databaseHelper = new DatabaseHelper(this);

        // Setup RecyclerView voi Adapter
        setupRecyclerView();

        // Setup FAB click - mo AddHikeActivity
        fabAddHike.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddHikeActivity.class);
            startActivity(intent);
        });
    }


    // ==================== ONRESUME ====================

    /**
     * onResume() chay khi Activity xuat hien lai (lan dau + khi quay lai tu Activity khac).
     * Day la noi thich hop de refresh list vi:
     * - User vua them hike moi tu AddHikeActivity -> can hien them
     * - User vua xoa hike o HikeDetailActivity -> can bo di
     */
    @Override
    protected void onResume() {
        super.onResume();
        loadHikes();
    }


    // ==================== SETUP RECYCLERVIEW ====================

    private void setupRecyclerView() {
        // LinearLayoutManager = xep item theo hang doc (nhu list thong thuong)
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Lay data lan dau (co the rong)
        hikeList = databaseHelper.getAllHikes();

        // Tao adapter voi data + click listener (chinh la MainActivity)
        hikeAdapter = new HikeAdapter(hikeList, this);
        recyclerView.setAdapter(hikeAdapter);
    }


    // ==================== LOAD HIKES TU DB ====================

    /**
     * Load lai danh sach hike tu database va update RecyclerView.
     */
    private void loadHikes() {
        hikeList = databaseHelper.getAllHikes();
        hikeAdapter.updateData(hikeList);

        // Kiem tra empty state
        if (hikeList.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            textViewEmpty.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            textViewEmpty.setVisibility(View.GONE);
        }
    }


    // ==================== CLICK LISTENER (tu HikeAdapter) ====================

    /**
     * Duoc goi khi user bam vao 1 hike trong list.
     * Tam thoi hien Toast - se thay bang mo HikeDetailActivity o buoc 3.5.
     */
    @Override
    public void onHikeClick(Hike hike) {
        Intent intent = new Intent(MainActivity.this, HikeDetailActivity.class);
        intent.putExtra(HikeDetailActivity.EXTRA_HIKE_ID, hike.getId());
        startActivity(intent);
    }
    // ==================== MENU (Reset Database) ====================

    /**
     * Nap file menu_main.xml vao Toolbar khi Activity duoc tao.
     * Duoc goi tu dong boi Android.
     */
    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    /**
     * Xu ly khi user bam vao 1 item trong menu.
     */
    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_reset_database) {
            showResetConfirmation();
            return true;
        }
        if (id == R.id.action_search) {
            Intent intent = new Intent(MainActivity.this,
                    com.example.mhike.activities.SearchActivity.class);
            startActivity(intent);
            return true;
        }
        if (id == R.id.action_statistics) {
            Intent intent = new Intent(MainActivity.this,
                    com.example.mhike.activities.StatisticsActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Hien dialog xac nhan truoc khi xoa toan bo data.
     */
    private void showResetConfirmation() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Reset Database")
                .setMessage("Are you sure you want to delete ALL hikes and observations?\n\nThis action cannot be undone.")
                .setPositiveButton("Reset", (dialog, which) -> resetDatabase())
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Xoa toan bo du lieu va refresh list.
     */
    private void resetDatabase() {
        databaseHelper.deleteAllHikes();
        Toast.makeText(this, "Database reset. All hikes deleted.", Toast.LENGTH_SHORT).show();
        loadHikes();  // Refresh list -> se hien empty state
    }
}