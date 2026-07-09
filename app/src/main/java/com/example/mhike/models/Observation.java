package com.example.mhike.models;

/**
 * Class Observation - đại diện cho 1 quan sát trong chuyến hike
 * Ví dụ: "Thấy 3 con nai lúc 10:30", "Trời đổ mưa nhỏ"
 *
 * Mỗi Observation gắn với 1 Hike thông qua hikeId (foreign key)
 * Tương ứng với bảng "observations" trong SQLite database
 */
public class Observation {

    // ========== THUỘC TÍNH ==========

    private long id;              // ID tự động tăng trong SQLite
    private long hikeId;          // ID của Hike mà observation này thuộc về (FK)
    private String observation;   // Nội dung quan sát (Required)
    private String time;          // Thời gian, format: "2026-07-15 10:30" (Required)
    private String comments;      // Ghi chú thêm (Optional)


    // ========== CONSTRUCTORS ==========

    public Observation() {
    }

    public Observation(long hikeId, String observation, String time, String comments) {
        this.hikeId = hikeId;
        this.observation = observation;
        this.time = time;
        this.comments = comments;
    }


    // ========== GETTERS & SETTERS ==========

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getHikeId() { return hikeId; }
    public void setHikeId(long hikeId) { this.hikeId = hikeId; }

    public String getObservation() { return observation; }
    public void setObservation(String observation) { this.observation = observation; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getComments() { return comments; }
    public void setComments(String comments) { this.comments = comments; }


    @Override
    public String toString() {
        return "Observation{" +
                "id=" + id +
                ", hikeId=" + hikeId +
                ", observation='" + observation + '\'' +
                ", time='" + time + '\'' +
                '}';
    }
}