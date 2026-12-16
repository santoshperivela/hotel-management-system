package com.hotel.app.services;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Singleton that owns the list of completed checkouts.
 *
 * Revenue is ONLY recorded here — never at booking time.
 *
 * Persistence: {@code completed_bookings.ser} via {@link DataManager}.
 */
public class RevenueService {

    private static final RevenueService INSTANCE = new RevenueService();

    /** All completed checkouts, in insertion order (oldest first). */
    private final List<CompletedBooking> completed = new ArrayList<>();

    private RevenueService() {
        // Load persisted records on first access
        List<CompletedBooking> saved = DataManager.loadCompletedBookings();
        if (saved != null) {
            completed.addAll(saved);
            System.out.println("Loaded " + completed.size() + " completed booking(s) from disk.");
        }
    }

    public static RevenueService getInstance() { return INSTANCE; }

    // ── Write ─────────────────────────────────────────────────────────

    /**
     * Records a completed checkout and immediately persists to disk.
     *
     * @param roomNumber  Room that was checked out
     * @param guestName   Guest name
     * @param finalBill   Total amount collected (base + any overstay charge)
     */
    public void recordCheckout(String roomNumber, String guestName, double finalBill) {
        completed.add(new CompletedBooking(roomNumber, guestName, LocalDate.now(), finalBill));
        DataManager.saveCompletedBookings(completed);
    }

    // ── Revenue queries ───────────────────────────────────────────────

    /** Total revenue from ALL completed checkouts. */
    public double getTotalRevenue() {
        return completed.stream().mapToDouble(CompletedBooking::getFinalBill).sum();
    }

    /**
     * Revenue from checkouts where the checkout date == today.
     * This is "today's revenue" — money received today.
     */
    public double getTodayRevenue() {
        LocalDate today = LocalDate.now();
        return completed.stream()
                .filter(b -> today.equals(b.getCheckOutDate()))
                .mapToDouble(CompletedBooking::getFinalBill)
                .sum();
    }

    /**
     * Room number that has contributed the most total revenue,
     * formatted as: "Room 101 (₹12000)" or "N/A" if no checkouts.
     */
    public String getHighestRevenueRoom() {
        return completed.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        CompletedBooking::getRoomNumber,
                        java.util.stream.Collectors.summingDouble(CompletedBooking::getFinalBill)))
                .entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(e -> "Room " + e.getKey()
                        + " (\u20B9" + String.format("%.0f", e.getValue()) + ")")
                .orElse("N/A");
    }

    /** All completed bookings (unmodifiable). */
    public List<CompletedBooking> getAll() {
        return Collections.unmodifiableList(completed);
    }
}
