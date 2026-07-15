package com.example.mhike.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.mhike.models.Hike;
import com.example.mhike.models.Observation;

import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper - class quản lý SQLite database cho app M-Hike
 *
 * Kế thừa SQLiteOpenHelper để tận dụng cơ chế quản lý version database của Android.
 * Class này chứa toàn bộ logic thao tác với 2 bảng: hikes và observations.
 *
 * Cách dùng ở Activity:
 *   DatabaseHelper db = new DatabaseHelper(this);
 *   db.insertHike(hike);
 *   List<Hike> list = db.getAllHikes();
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // ==================== PHẦN 1: HẰNG SỐ (CONSTANTS) ====================
    // Đặt tên bảng, cột thành hằng số để tránh gõ sai (typo) khi dùng lại

    // Tên file database và version
    private static final String DATABASE_NAME = "mhike.db";
    private static final int DATABASE_VERSION = 1;  // Tăng số này khi đổi schema

    // ---- Bảng hikes ----
    private static final String TABLE_HIKES = "hikes";
    private static final String COL_HIKE_ID = "id";
    private static final String COL_HIKE_NAME = "name";
    private static final String COL_HIKE_LOCATION = "location";
    private static final String COL_HIKE_DATE = "date";
    private static final String COL_HIKE_PARKING = "parking";
    private static final String COL_HIKE_LENGTH = "length";
    private static final String COL_HIKE_DIFFICULTY = "difficulty";
    private static final String COL_HIKE_DESCRIPTION = "description";
    private static final String COL_HIKE_WEATHER = "weather";
    private static final String COL_HIKE_ELEVATION = "elevation_gain";

    // ---- Bảng observations ----
    private static final String TABLE_OBSERVATIONS = "observations";
    private static final String COL_OBS_ID = "id";
    private static final String COL_OBS_HIKE_ID = "hike_id";
    private static final String COL_OBS_OBSERVATION = "observation";
    private static final String COL_OBS_TIME = "time";
    private static final String COL_OBS_COMMENTS = "comments";


    // ==================== PHẦN 2: CONSTRUCTOR & LIFECYCLE ====================

    /**
     * Constructor - context là Activity đang gọi (VD: MainActivity.this)
     */
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Chạy 1 LẦN DUY NHẤT khi database được tạo lần đầu.
     * Đây là nơi viết lệnh CREATE TABLE.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        // Câu lệnh SQL tạo bảng hikes
        String createHikeTable = "CREATE TABLE " + TABLE_HIKES + " (" +
                COL_HIKE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_HIKE_NAME + " TEXT NOT NULL, " +
                COL_HIKE_LOCATION + " TEXT NOT NULL, " +
                COL_HIKE_DATE + " TEXT NOT NULL, " +
                COL_HIKE_PARKING + " INTEGER NOT NULL, " +   // 0=No, 1=Yes
                COL_HIKE_LENGTH + " REAL NOT NULL, " +        // Số thực (double)
                COL_HIKE_DIFFICULTY + " TEXT NOT NULL, " +
                COL_HIKE_DESCRIPTION + " TEXT, " +
                COL_HIKE_WEATHER + " TEXT, " +
                COL_HIKE_ELEVATION + " INTEGER" +
                ")";

        // Câu lệnh SQL tạo bảng observations
        // Có FOREIGN KEY tham chiếu tới bảng hikes
        // ON DELETE CASCADE: khi xóa 1 hike thì tất cả observations của nó cũng bị xóa
        String createObsTable = "CREATE TABLE " + TABLE_OBSERVATIONS + " (" +
                COL_OBS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_OBS_HIKE_ID + " INTEGER NOT NULL, " +
                COL_OBS_OBSERVATION + " TEXT NOT NULL, " +
                COL_OBS_TIME + " TEXT NOT NULL, " +
                COL_OBS_COMMENTS + " TEXT, " +
                "FOREIGN KEY(" + COL_OBS_HIKE_ID + ") REFERENCES " +
                TABLE_HIKES + "(" + COL_HIKE_ID + ") ON DELETE CASCADE" +
                ")";

        // Thực thi 2 câu lệnh trên
        db.execSQL(createHikeTable);
        db.execSQL(createObsTable);
    }

    /**
     * Chạy khi DATABASE_VERSION tăng lên (bạn đổi schema).
     * Cách đơn giản nhất: xóa hết bảng cũ, tạo lại từ đầu.
     * Cách này mất dữ liệu cũ - trong production cần migration cẩn thận hơn.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBSERVATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HIKES);
        onCreate(db);
    }

    /**
     * Bật foreign key mỗi khi mở database.
     * SQLite mặc định tắt FK - phải bật ở đây thì ON DELETE CASCADE mới hoạt động.
     */
    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys=ON;");
        }
    }


    // ==================== PHẦN 3: CRUD CHO HIKE ====================

    /**
     * Thêm 1 hike mới vào database.
     * @return ID của hike vừa insert, hoặc -1 nếu lỗi
     */
    public long insertHike(Hike hike) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_HIKE_NAME, hike.getName());
        values.put(COL_HIKE_LOCATION, hike.getLocation());
        values.put(COL_HIKE_DATE, hike.getDate());
        values.put(COL_HIKE_PARKING, hike.isParking() ? 1 : 0);  // boolean → int
        values.put(COL_HIKE_LENGTH, hike.getLength());
        values.put(COL_HIKE_DIFFICULTY, hike.getDifficulty());
        values.put(COL_HIKE_DESCRIPTION, hike.getDescription());
        values.put(COL_HIKE_WEATHER, hike.getWeather());
        values.put(COL_HIKE_ELEVATION, hike.getElevationGain());

        long id = db.insert(TABLE_HIKES, null, values);
        db.close();
        return id;
    }

    /**
     * Lấy TẤT CẢ hike trong database, sắp xếp theo ngày mới nhất trước.
     */
    public List<Hike> getAllHikes() {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Câu SQL: SELECT * FROM hikes ORDER BY date DESC
        String sql = "SELECT * FROM " + TABLE_HIKES + " ORDER BY " + COL_HIKE_DATE + " DESC";
        Cursor cursor = db.rawQuery(sql, null);

        // Duyệt từng dòng kết quả
        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToHike(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();  // BẮT BUỘC đóng cursor
        db.close();
        return list;
    }

    /**
     * Lấy 1 hike theo ID, hoặc null nếu không tìm thấy.
     */
    public Hike getHikeById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Hike hike = null;

        String sql = "SELECT * FROM " + TABLE_HIKES + " WHERE " + COL_HIKE_ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)});

        if (cursor.moveToFirst()) {
            hike = cursorToHike(cursor);
        }

        cursor.close();
        db.close();
        return hike;
    }

    /**
     * Cập nhật 1 hike (dựa trên id).
     * @return số dòng bị ảnh hưởng (1 nếu thành công, 0 nếu không tìm thấy)
     */
    public int updateHike(Hike hike) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_HIKE_NAME, hike.getName());
        values.put(COL_HIKE_LOCATION, hike.getLocation());
        values.put(COL_HIKE_DATE, hike.getDate());
        values.put(COL_HIKE_PARKING, hike.isParking() ? 1 : 0);
        values.put(COL_HIKE_LENGTH, hike.getLength());
        values.put(COL_HIKE_DIFFICULTY, hike.getDifficulty());
        values.put(COL_HIKE_DESCRIPTION, hike.getDescription());
        values.put(COL_HIKE_WEATHER, hike.getWeather());
        values.put(COL_HIKE_ELEVATION, hike.getElevationGain());

        int rows = db.update(TABLE_HIKES, values,
                COL_HIKE_ID + " = ?",
                new String[]{String.valueOf(hike.getId())});
        db.close();
        return rows;
    }

    /**
     * Xóa 1 hike theo ID. Nhờ ON DELETE CASCADE, tất cả observations của
     * hike này cũng tự động bị xóa.
     */
    public int deleteHike(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_HIKES,
                COL_HIKE_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    /**
     * Xóa TOÀN BỘ dữ liệu trong 2 bảng - dùng cho nút "Reset Database".
     */
    public void deleteAllHikes() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_OBSERVATIONS, null, null);  // Xóa observations trước
        db.delete(TABLE_HIKES, null, null);         // Rồi xóa hikes
        db.close();
    }


    // ==================== PHẦN 4: CRUD CHO OBSERVATION ====================

    public long insertObservation(Observation obs) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_OBS_HIKE_ID, obs.getHikeId());
        values.put(COL_OBS_OBSERVATION, obs.getObservation());
        values.put(COL_OBS_TIME, obs.getTime());
        values.put(COL_OBS_COMMENTS, obs.getComments());

        long id = db.insert(TABLE_OBSERVATIONS, null, values);
        db.close();
        return id;
    }

    /**
     * Lấy tất cả observation thuộc về 1 hike, sắp xếp theo thời gian mới nhất trước.
     */
    public List<Observation> getObservationsByHikeId(long hikeId) {
        List<Observation> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT * FROM " + TABLE_OBSERVATIONS +
                " WHERE " + COL_OBS_HIKE_ID + " = ?" +
                " ORDER BY " + COL_OBS_TIME + " DESC";
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(hikeId)});

        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToObservation(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return list;
    }

    public Observation getObservationById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Observation obs = null;

        String sql = "SELECT * FROM " + TABLE_OBSERVATIONS + " WHERE " + COL_OBS_ID + " = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(id)});

        if (cursor.moveToFirst()) {
            obs = cursorToObservation(cursor);
        }

        cursor.close();
        db.close();
        return obs;
    }

    public int updateObservation(Observation obs) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_OBS_OBSERVATION, obs.getObservation());
        values.put(COL_OBS_TIME, obs.getTime());
        values.put(COL_OBS_COMMENTS, obs.getComments());

        int rows = db.update(TABLE_OBSERVATIONS, values,
                COL_OBS_ID + " = ?",
                new String[]{String.valueOf(obs.getId())});
        db.close();
        return rows;
    }

    public int deleteObservation(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_OBSERVATIONS,
                COL_OBS_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }


    // ==================== PHẦN 5: SEARCH (Tính năng d) ====================

    /**
     * Tìm hike theo tên (LIKE '%keyword%')
     */
    public List<Hike> searchHikesByName(String keyword) {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String sql = "SELECT * FROM " + TABLE_HIKES +
                " WHERE " + COL_HIKE_NAME + " LIKE ?" +
                " ORDER BY " + COL_HIKE_NAME;
        Cursor cursor = db.rawQuery(sql, new String[]{"%" + keyword + "%"});

        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToHike(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return list;
    }

    /**
     * Tìm nâng cao - có thể truyền null cho tiêu chí không muốn dùng.
     * VD: searchHikesAdvanced("Snowdon", null, null, null) → chỉ tìm theo tên.
     */
    public List<Hike> searchHikesAdvanced(String name, String location,
                                          Double minLength, String date) {
        List<Hike> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder sql = new StringBuilder("SELECT * FROM " + TABLE_HIKES + " WHERE 1=1");
        List<String> args = new ArrayList<>();

        if (name != null && !name.isEmpty()) {
            sql.append(" AND ").append(COL_HIKE_NAME).append(" LIKE ?");
            args.add("%" + name + "%");
        }
        if (location != null && !location.isEmpty()) {
            sql.append(" AND ").append(COL_HIKE_LOCATION).append(" LIKE ?");
            args.add("%" + location + "%");
        }
        if (minLength != null) {
            sql.append(" AND ").append(COL_HIKE_LENGTH).append(" >= ?");
            args.add(String.valueOf(minLength));
        }
        if (date != null && !date.isEmpty()) {
            sql.append(" AND ").append(COL_HIKE_DATE).append(" = ?");
            args.add(date);
        }

        Cursor cursor = db.rawQuery(sql.toString(), args.toArray(new String[0]));

        if (cursor.moveToFirst()) {
            do {
                list.add(cursorToHike(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return list;
    }


    // ==================== PHẦN 6: HÀM TIỆN ÍCH (HELPER) ====================

    /**
     * Chuyển 1 dòng Cursor thành object Hike.
     * Đặt trong 1 hàm riêng để tránh lặp code ở nhiều nơi.
     */
    private Hike cursorToHike(Cursor cursor) {
        Hike hike = new Hike();
        hike.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_HIKE_ID)));
        hike.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_HIKE_NAME)));
        hike.setLocation(cursor.getString(cursor.getColumnIndexOrThrow(COL_HIKE_LOCATION)));
        hike.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_HIKE_DATE)));
        hike.setParking(cursor.getInt(cursor.getColumnIndexOrThrow(COL_HIKE_PARKING)) == 1);
        hike.setLength(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_HIKE_LENGTH)));
        hike.setDifficulty(cursor.getString(cursor.getColumnIndexOrThrow(COL_HIKE_DIFFICULTY)));
        hike.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_HIKE_DESCRIPTION)));
        hike.setWeather(cursor.getString(cursor.getColumnIndexOrThrow(COL_HIKE_WEATHER)));
        hike.setElevationGain(cursor.getInt(cursor.getColumnIndexOrThrow(COL_HIKE_ELEVATION)));
        return hike;
    }

    /**
     * Chuyển 1 dòng Cursor thành object Observation.
     */
    private Observation cursorToObservation(Cursor cursor) {
        Observation obs = new Observation();
        obs.setId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_OBS_ID)));
        obs.setHikeId(cursor.getLong(cursor.getColumnIndexOrThrow(COL_OBS_HIKE_ID)));
        obs.setObservation(cursor.getString(cursor.getColumnIndexOrThrow(COL_OBS_OBSERVATION)));
        obs.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COL_OBS_TIME)));
        obs.setComments(cursor.getString(cursor.getColumnIndexOrThrow(COL_OBS_COMMENTS)));
        return obs;
    }
    // ==================== PHẦN 7: STATISTICS (Feature g) ====================

    /**
     * Đếm tổng số hike trong database.
     */
    public int getTotalHikes() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_HIKES, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    /**
     * Tính tổng quãng đường (km) của tất cả hike.
     */
    public double getTotalLength() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_HIKE_LENGTH + ") FROM " + TABLE_HIKES, null);
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    /**
     * Tính độ dài trung bình mỗi hike.
     */
    public double getAverageLength() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT AVG(" + COL_HIKE_LENGTH + ") FROM " + TABLE_HIKES, null);
        double avg = 0;
        if (cursor.moveToFirst()) {
            avg = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return avg;
    }

    /**
     * Đếm số hike theo độ khó (Easy/Medium/Hard).
     */
    public int getHikeCountByDifficulty(String difficulty) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_HIKES + " WHERE " + COL_HIKE_DIFFICULTY + " = ?",
                new String[]{difficulty});
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    /**
     * Lấy hike dài nhất (trả về tên + độ dài).
     */
    public String getLongestHike() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_HIKE_NAME + ", " + COL_HIKE_LENGTH +
                        " FROM " + TABLE_HIKES +
                        " ORDER BY " + COL_HIKE_LENGTH + " DESC LIMIT 1", null);
        String result = "N/A";
        if (cursor.moveToFirst()) {
            String name = cursor.getString(0);
            double length = cursor.getDouble(1);
            result = name + " (" + length + " km)";
        }
        cursor.close();
        db.close();
        return result;
    }

    /**
     * Đếm số hike có bãi đỗ xe.
     */
    public int getHikesWithParking() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_HIKES + " WHERE " + COL_HIKE_PARKING + " = 1", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    /**
     * Đếm tổng số observations trong toàn database.
     */
    public int getTotalObservations() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_OBSERVATIONS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }
}