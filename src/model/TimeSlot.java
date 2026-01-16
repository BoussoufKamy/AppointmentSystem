package model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class TimeSlot {

    private final String id;
    private final String staffName;
    private final LocalDateTime startTime;

    private AvailabilityStatus status;

    // Create a new slot (auto id)
    public TimeSlot(String staffName, LocalDateTime startTime) {
        this(UUID.randomUUID().toString(), staffName, startTime, AvailabilityStatus.AVAILABLE);
    }

    // Full constructor (useful later for loading from file)
    public TimeSlot(String id, String staffName, LocalDateTime startTime, AvailabilityStatus status) {
        if (isBlank(id)) throw new IllegalArgumentException("id cannot be empty");
        if (isBlank(staffName)) throw new IllegalArgumentException("staffName cannot be empty");
        if (startTime == null) throw new IllegalArgumentException("startTime cannot be null");
        if (status == null) throw new IllegalArgumentException("status cannot be null");

        this.id = id;
        this.staffName = staffName.trim();
        this.startTime = startTime;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getStaffName() {
        return staffName;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public AvailabilityStatus getStatus() {
        return status;
    }

    public boolean isAvailable() {
        return status == AvailabilityStatus.AVAILABLE;
    }

    public void book() {
        if (status == AvailabilityStatus.BOOKED) {
            throw new IllegalStateException("TimeSlot is already booked");
        }
        status = AvailabilityStatus.BOOKED;
    }

    public void free() {
        status = AvailabilityStatus.AVAILABLE;
    }

    @Override
    public String toString() {
        return "TimeSlot{" +
                "id='" + id + '\'' +
                ", staffName='" + staffName + '\'' +
                ", startTime=" + startTime +
                ", status=" + status +
                '}';
    }

    // Identity by id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimeSlot)) return false;
        TimeSlot timeSlot = (TimeSlot) o;
        return id.equals(timeSlot.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
