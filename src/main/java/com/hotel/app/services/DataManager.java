package com.hotel.app.services;

import com.hotel.app.models.AbstractRoom;
import com.hotel.app.models.BookingPair;
import com.hotel.app.models.Customer;
import com.hotel.app.models.SystemLog;
import com.hotel.app.models.SystemUser;

import java.io.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class DataManager {

    private static final String LOGS_FILE = "system_logs.ser";

    // ── Existing billing audit log (unchanged) ────────────────────────
    public static void logAction(String action) {
        try (RandomAccessFile raf = new RandomAccessFile("billing_log.dat", "rw")) {
            raf.seek(raf.length());
            raf.writeUTF(new Date().toString() + " - " + action + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ── Hotel data (rooms, bookings, users) ───────────────────────────
    public static void saveData(List<AbstractRoom> r, List<BookingPair<Customer, AbstractRoom>> b, Map<String, SystemUser> u) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("hotel_data.ser"))) {
            oos.writeObject(r);
            oos.writeObject(b);
            oos.writeObject(u);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Object[] loadData() {
        File f = new File("hotel_data.ser");
        if (!f.exists()) return null;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Object rooms    = ois.readObject();
            Object bookings = ois.readObject();
            Object users    = null;
            try { users = ois.readObject(); } catch (Exception ignored) {}
            return new Object[]{rooms, bookings, users};
        } catch (Exception e) {
            return null;
        }
    }

    // ── Persistent system logs ────────────────────────────────────────

    /**
     * Saves the supplied log list to {@value LOGS_FILE}.
     * Thread-safe via a temporary file + atomic rename.
     */
    @SuppressWarnings("unchecked")
    public static void saveLogs(List<SystemLog> logs) {
        File tmp = new File(LOGS_FILE + ".tmp");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(tmp))) {
            oos.writeObject(new ArrayList<>(logs)); // defensive copy
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        
        // Replace file AFTER stream is closed
        try {
            File dest = new File(LOGS_FILE);
            java.nio.file.Files.move(tmp.toPath(), dest.toPath(), 
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING, 
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException ex) {
            System.err.println("Failed to move log file: " + ex.getMessage());
        }
    }

    /**
     * Loads previously persisted logs from {@value LOGS_FILE}.
     * Returns an empty list if the file does not exist or cannot be read.
     */
    @SuppressWarnings("unchecked")
    public static List<SystemLog> loadLogs() {
        File f = new File(LOGS_FILE);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (List<SystemLog>) ois.readObject();
        } catch (Exception e) {
            System.err.println("Could not load logs: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // ── Completed bookings (checkout‐based revenue tracking) ───────────

    private static final String COMPLETED_FILE = "completed_bookings.ser";

    public static void saveCompletedBookings(List<com.hotel.app.services.CompletedBooking> records) {
        File tmp = new File(COMPLETED_FILE + ".tmp");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(tmp))) {
            oos.writeObject(new ArrayList<>(records));
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        
        // Replace file AFTER stream is closed
        try {
            File dest = new File(COMPLETED_FILE);
            java.nio.file.Files.move(tmp.toPath(), dest.toPath(), 
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING, 
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException ex) {
            System.err.println("Failed to move completed bookings file: " + ex.getMessage());
        }
    }

    /** Loads completed checkout records from {@value COMPLETED_FILE}. Returns empty list if missing. */
    @SuppressWarnings("unchecked")
    public static List<CompletedBooking> loadCompletedBookings() {
        File f = new File(COMPLETED_FILE);
        if (!f.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (List<CompletedBooking>) ois.readObject();
        } catch (Exception e) {
            System.err.println("Could not load completed bookings: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
