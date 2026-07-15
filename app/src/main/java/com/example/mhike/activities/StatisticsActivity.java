package com.example.mhike.activities;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.mhike.R;
import com.example.mhike.database.DatabaseHelper;

import java.util.Locale;

/**
 * StatisticsActivity - man hinh thong ke (Feature g - Extra)
 *
 * Hien cac so lieu tong hop tu database:
 * - Tong so hike, observations, hike co parking
 * - Tong quang duong, trung binh, hike dai nhat
 * - So hike theo do kho
 */
public class StatisticsActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_statistics);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseHelper = new DatabaseHelper(this);
        loadStatistics();
    }

    private void loadStatistics() {
        // Overview
        int totalHikes = databaseHelper.getTotalHikes();
        int totalObs = databaseHelper.getTotalObservations();
        int withParking = databaseHelper.getHikesWithParking();

        ((TextView) findViewById(R.id.textTotalHikes))
                .setText("Total Hikes: " + totalHikes);
        ((TextView) findViewById(R.id.textTotalObservations))
                .setText("Total Observations: " + totalObs);
        ((TextView) findViewById(R.id.textHikesWithParking))
                .setText("Hikes with Parking: " + withParking);

        // Distance
        double totalLength = databaseHelper.getTotalLength();
        double avgLength = databaseHelper.getAverageLength();
        String longest = databaseHelper.getLongestHike();

        ((TextView) findViewById(R.id.textTotalLength))
                .setText(String.format(Locale.getDefault(), "Total Distance: %.1f km", totalLength));
        ((TextView) findViewById(R.id.textAverageLength))
                .setText(String.format(Locale.getDefault(), "Average Length: %.1f km", avgLength));
        ((TextView) findViewById(R.id.textLongestHike))
                .setText("Longest Hike: " + longest);

        // By Difficulty
        int easy = databaseHelper.getHikeCountByDifficulty("Easy");
        int medium = databaseHelper.getHikeCountByDifficulty("Medium");
        int hard = databaseHelper.getHikeCountByDifficulty("Hard");

        ((TextView) findViewById(R.id.textEasyCount)).setText("Easy: " + easy);
        ((TextView) findViewById(R.id.textMediumCount)).setText("Medium: " + medium);
        ((TextView) findViewById(R.id.textHardCount)).setText("Hard: " + hard);
    }
}