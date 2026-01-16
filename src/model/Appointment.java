package model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public class Appointment {

    private final String id;
    private final String clientName;
    private final String staffName;
    private final String serviceName;
    private final LocalDateTime startTime;

    private AppointmentStatus status;

    // Create a new appointment (auto id)
    public Appointment(String clientName, String staffName, String serviceName, LocalDateTime startTime) {
        this(UUID.randomUUID().toString(), clientName, staffName, serviceName, startTime, AppointmentStatus.BOOKED);
    }

    // Create an appointment with all fields (useful later when loading from file)
    public Appointment(String id, String clientName, String staffName, String serviceName,
                       LocalDateTime startTime, AppointmentStatus status) {

        if (isBlank(id)) throw new IllegalArgumentException("id cannot be empty");
        if (isBlank(clientName)) throw new IllegalArgumentException("clientName cannot be empty");
        if (isBlank(staffName)) throw new IllegalArgumentException("staffName cannot be empty");
        if (isBlank(serviceName)) throw new IllegalArgumentException("serviceName cannot be empty");
        if (startTime == null) throw new IllegalArgumentException("startTime cannot be null");
        if (status == null) throw new IllegalArgumentException("status cannot be null");

        this.id = id;
        this.clientName = clientName.trim();
        this.staffName = staffName.trim();
        this.serviceName = serviceName.trim();
        this.startTime = startTime;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public String getClientName() {
        return clientName;
    }

    public String getStaffName() {
        return staffName;
    }

    public String getServiceName() {
        return serviceName;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public void cancel() {
        if (status == AppointmentStatus.CANCELLED) return;
        if (status == AppointmentStatus.COMPLETED) {
            throw new IllegalStateException("Cannot cancel a completed appointment");
        }
        status = AppointmentStatus.CANCELLED;
    }

    public void complete() {
        if (status == AppointmentStatus.CANCELLED) {
            throw new IllegalStateException("Cannot complete a cancelled appointment");
        }
        status = AppointmentStatus.COMPLETED;
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "id='" + id + '\'' +
                ", clientName='" + clientName + '\'' +
                ", staffName='" + staffName + '\'' +
                ", serviceName='" + serviceName + '\'' +
                ", startTime=" + startTime +
                ", status=" + status +
                '}';
    }

    // Important: identity by id (good for lists, tables, saving/loading)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Appointment)) return false;
        Appointment that = (Appointment) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}
