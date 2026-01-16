package persistence;

import model.Appointment;
import model.AppointmentStatus;
import model.AvailabilityStatus;
import model.TimeSlot;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CsvStorage {

    // ---- Appointments ----
    public static void saveAppointments(List<Appointment> appointments, String filePath) {
        ensureParentFolderExists(filePath);

        try (PrintWriter out = new PrintWriter(new FileWriter(filePath))) {
            out.println("id,clientName,staffName,serviceName,startTime,status");

            for (Appointment a : appointments) {
                out.printf("%s,%s,%s,%s,%s,%s%n",
                        escape(a.getId()),
                        escape(a.getClientName()),
                        escape(a.getStaffName()),
                        escape(a.getServiceName()),
                        a.getStartTime(),
                        a.getStatus()
                );
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save appointments: " + e.getMessage(), e);
        }
    }

    public static List<Appointment> loadAppointments(String filePath) {
        List<Appointment> result = new ArrayList<>();
        Path p = Path.of(filePath);

        if (!Files.exists(p)) return result;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine(); // header
            if (line == null) return result;

            while ((line = br.readLine()) != null) {
                String[] parts = splitCsv(line);
                if (parts.length != 6) continue;

                String id = unescape(parts[0]);
                String clientName = unescape(parts[1]);
                String staffName = unescape(parts[2]);
                String serviceName = unescape(parts[3]);
                LocalDateTime startTime = LocalDateTime.parse(parts[4]);
                AppointmentStatus status = AppointmentStatus.valueOf(parts[5]);

                result.add(new Appointment(id, clientName, staffName, serviceName, startTime, status));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load appointments: " + e.getMessage(), e);
        }

        return result;
    }

    // ---- TimeSlots ----
    public static void saveTimeSlots(List<TimeSlot> timeSlots, String filePath) {
        ensureParentFolderExists(filePath);

        try (PrintWriter out = new PrintWriter(new FileWriter(filePath))) {
            out.println("id,staffName,startTime,status");

            for (TimeSlot s : timeSlots) {
                out.printf("%s,%s,%s,%s%n",
                        escape(s.getId()),
                        escape(s.getStaffName()),
                        s.getStartTime(),
                        s.getStatus()
                );
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save timeSlots: " + e.getMessage(), e);
        }
    }

    public static List<TimeSlot> loadTimeSlots(String filePath) {
        List<TimeSlot> result = new ArrayList<>();
        Path p = Path.of(filePath);

        if (!Files.exists(p)) return result;

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine(); // header
            if (line == null) return result;

            while ((line = br.readLine()) != null) {
                String[] parts = splitCsv(line);
                if (parts.length != 4) continue;

                String id = unescape(parts[0]);
                String staffName = unescape(parts[1]);
                LocalDateTime startTime = LocalDateTime.parse(parts[2]);
                AvailabilityStatus status = AvailabilityStatus.valueOf(parts[3]);

                result.add(new TimeSlot(id, staffName, startTime, status));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load timeSlots: " + e.getMessage(), e);
        }

        return result;
    }

    // ---- Helpers ----
    private static void ensureParentFolderExists(String filePath) {
        Path parent = Path.of(filePath).getParent();
        if (parent != null) {
            try {
                Files.createDirectories(parent);
            } catch (IOException e) {
                throw new RuntimeException("Cannot create folder: " + parent, e);
            }
        }
    }

    // Very simple escaping: replace commas and quotes
    private static String escape(String s) {
        if (s == null) return "";
        String value = s.replace("\"", "\"\"");
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value + "\"";
        }
        return value;
    }

    private static String unescape(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() >= 2) {
            s = s.substring(1, s.length() - 1).replace("\"\"", "\"");
        }
        return s;
    }

    // Minimal CSV split that supports quoted fields
    private static String[] splitCsv(String line) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"' ) {
                inQuotes = !inQuotes;
                current.append(c);
            } else if (c == ',' && !inQuotes) {
                parts.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        parts.add(current.toString());
        return parts.toArray(new String[0]);
    }
}
