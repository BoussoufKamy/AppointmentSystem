package service;

import model.Appointment;
import model.TimeSlot;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class BookingService {

    // Core service responsible for booking, cancellation, and slot management


    private final List<TimeSlot> timeSlots;
    private final List<Appointment> appointments;

    // Empty service
    public BookingService() {
        this(new ArrayList<>(), new ArrayList<>());
    }

    // Load service from saved data
    public BookingService(List<TimeSlot> loadedSlots, List<Appointment> loadedAppointments) {
        this.timeSlots = new ArrayList<>(loadedSlots == null ? List.of() : loadedSlots);
        this.appointments = new ArrayList<>(loadedAppointments == null ? List.of() : loadedAppointments);
        sortTimeSlots();
    }

    // ----- Read-only copies (safe for UI display) -----
    public List<TimeSlot> getTimeSlots() {
        return new ArrayList<>(timeSlots);
    }

    public List<Appointment> getAppointments() {
        return new ArrayList<>(appointments);
    }

    // ----- Core operations -----

    /**
     * Adds a time slot if it doesn't already exist for the same staff and start time.
     */
    public void addTimeSlot(TimeSlot slot) {
        if (slot == null) throw new IllegalArgumentException("slot cannot be null");

        // Prevent duplicates (feature)
        if (findSlot(slot.getStaffName(), slot.getStartTime()) != null) {
            throw new IllegalStateException("This time slot already exists for " +
                    slot.getStaffName() + " at " + slot.getStartTime());
        }

        timeSlots.add(slot);
        sortTimeSlots();
    }

    /**
     * Books an appointment on an existing AVAILABLE time slot.
     */
    public Appointment book(String clientName, String staffName, String serviceName, LocalDateTime startTime) {
        TimeSlot slot = findSlot(staffName, startTime);

        if (slot == null) {
            throw new IllegalStateException("No slot exists for " + staffName + " at " + startTime);
        }
        if (!slot.isAvailable()) {
            throw new IllegalStateException("Slot is already booked for " + staffName + " at " + startTime);
        }

        slot.book();
        Appointment appointment = new Appointment(clientName, staffName, serviceName, startTime);
        appointments.add(appointment);
        return appointment;
    }

    /**
     * Cancels an appointment and frees the matching slot (if found).
     */
    public void cancel(Appointment appointment) {
        if (appointment == null) throw new IllegalArgumentException("appointment cannot be null");

        appointment.cancel();
        TimeSlot slot = findSlot(appointment.getStaffName(), appointment.getStartTime());
        if (slot != null) {
            slot.free();
        }
    }

    /**
     * Optional feature: delete a slot ONLY if it is AVAILABLE.
     */
    public void deleteTimeSlot(String staffName, LocalDateTime startTime) {
        TimeSlot slot = findSlot(staffName, startTime);
        if (slot == null) throw new IllegalStateException("Slot not found.");
        if (!slot.isAvailable()) throw new IllegalStateException("Cannot delete a booked slot.");

        timeSlots.remove(slot);
    }

    // ----- Helpers -----

    private TimeSlot findSlot(String staffName, LocalDateTime startTime) {
        for (TimeSlot slot : timeSlots) {
            if (slot.getStaffName().equalsIgnoreCase(staffName)
                    && slot.getStartTime().equals(startTime)) {
                return slot;
            }
        }
        return null;
    }

    private void sortTimeSlots() {
        timeSlots.sort(Comparator.comparing(TimeSlot::getStartTime));
    }
}
