package com.example.mhike.models;

/**
 * Class Hike - đại diện cho 1 chuyến hike (đi bộ đường dài)
 * Đây là "Model" - chỉ chứa dữ liệu, không có logic phức tạp
 *
 * Tương ứng với bảng "hikes" trong SQLite database
 */
public class Hike {

    // ========== THUỘC TÍNH (FIELDS) ==========
    // private = chỉ class Hike này truy cập được
    // Muốn đọc/ghi từ ngoài, phải qua getter/setter

    private long id;              // ID tự động tăng trong SQLite
    private String name;          // Tên hike (Required)
    private String location;      // Địa điểm (Required)
    private String date;          // Ngày hike, format ISO: "2026-07-15" (Required)
    private boolean parking;      // Có bãi đỗ xe? true/false (Required)
    private double length;        // Độ dài, đơn vị km (Required)
    private String difficulty;    // Độ khó: "Easy"/"Medium"/"Hard" (Required)
    private String description;   // Mô tả (Optional - có thể null)

    // 2 field bổ sung (thỏa mãn yêu cầu "≥2 field tự sáng tạo" trong spec)
    private String weather;         // Dự báo thời tiết (Optional)
    private int elevationGain;      // Độ chênh cao, đơn vị mét (Optional)


    // ========== CONSTRUCTORS ==========

    /**
     * Constructor rỗng - cần thiết cho một số framework
     * (VD: khi đọc dữ liệu từ database)
     */
    public Hike() {
    }

    /**
     * Constructor đầy đủ - dùng khi tạo Hike mới với đủ dữ liệu
     * Chưa có id vì id sẽ được SQLite tự sinh khi insert
     */
    public Hike(String name, String location, String date, boolean parking,
                double length, String difficulty, String description,
                String weather, int elevationGain) {
        this.name = name;
        this.location = location;
        this.date = date;
        this.parking = parking;
        this.length = length;
        this.difficulty = difficulty;
        this.description = description;
        this.weather = weather;
        this.elevationGain = elevationGain;
    }


    // ========== GETTERS & SETTERS ==========

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public boolean isParking() { return parking; }
    public void setParking(boolean parking) { this.parking = parking; }

    public double getLength() { return length; }
    public void setLength(double length) { this.length = length; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getWeather() { return weather; }
    public void setWeather(String weather) { this.weather = weather; }

    public int getElevationGain() { return elevationGain; }
    public void setElevationGain(int elevationGain) { this.elevationGain = elevationGain; }


    // ========== TOSTRING (hữu ích khi debug) ==========

    @Override
    public String toString() {
        return "Hike{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", location='" + location + '\'' +
                ", date='" + date + '\'' +
                '}';
    }
}