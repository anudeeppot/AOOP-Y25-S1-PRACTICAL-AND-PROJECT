import java.time.LocalDate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Case Study 4: Hotel Reservations and Date Ranges
 * Demonstrates valid date ranges, overlap prevention, payment guarantee,
 * reservation lifecycle and cancellation/refund rules.
 *
 * Compile: javac CaseStudy4HotelReservations.java
 * Run:     java CaseStudy4HotelReservations
 */
public class CaseStudy4HotelReservations {

    // Value object: half-open date interval [checkIn, checkOut)
    record StayPeriod(LocalDate checkIn, LocalDate checkOut) {
        StayPeriod {
            Objects.requireNonNull(checkIn, "Check-in is required");
            Objects.requireNonNull(checkOut, "Check-out is required");
            if (!checkOut.isAfter(checkIn)) {
                throw new IllegalArgumentException("Check-out must be after check-in");
            }
        }

        long nights() {
            return ChronoUnit.DAYS.between(checkIn, checkOut);
        }

        boolean overlaps(StayPeriod other) {
            Objects.requireNonNull(other);
            return checkIn.isBefore(other.checkOut())
                    && other.checkIn().isBefore(checkOut);
        }
    }

    record Guest(String id, String name) {
        Guest {
            if (id == null || id.isBlank() || name == null || name.isBlank())
                throw new IllegalArgumentException("Guest ID and name are required");
        }
    }

    record RoomIdentifier(String value) {
        RoomIdentifier {
            if (value == null || value.isBlank())
                throw new IllegalArgumentException("Room ID is required");
        }
    }

    record PaymentGuarantee(String reference, double guaranteedAmount) {
        PaymentGuarantee {
            if (reference == null || reference.isBlank())
                throw new IllegalArgumentException("Guarantee reference required");
            if (guaranteedAmount <= 0)
                throw new IllegalArgumentException("Guarantee amount must be positive");
        }
    }

    enum ReservationState {
        REQUESTED, CONFIRMED, CHECKED_IN, COMPLETED, CANCELLED
    }

    static class Reservation {
        private final String id;
        private final Guest guest;
        private final RoomIdentifier roomId;
        private final StayPeriod stay;
        private final double price;
        private final String currency;
        private final double cancellationFee;
        private ReservationState state = ReservationState.REQUESTED;
        private PaymentGuarantee guarantee;

        Reservation(String id, Guest guest, RoomIdentifier roomId,
                   StayPeriod stay, double price, String currency,
                   double cancellationFee) {
            if (id == null || id.isBlank()) throw new IllegalArgumentException("ID required");
            this.id = id;
            this.guest = Objects.requireNonNull(guest);
            this.roomId = Objects.requireNonNull(roomId);
            this.stay = Objects.requireNonNull(stay);
            if (price <= 0 || cancellationFee < 0)
                throw new IllegalArgumentException("Invalid price or cancellation fee");
            this.price = price;
            this.currency = Objects.requireNonNull(currency);
            this.cancellationFee = cancellationFee;
        }

        void confirm(PaymentGuarantee guarantee) {
            if (state != ReservationState.REQUESTED)
                throw new IllegalStateException("Only requested bookings can be confirmed");
            this.guarantee = Objects.requireNonNull(guarantee);
            if (guarantee.guaranteedAmount() < price)
                throw new IllegalArgumentException("Payment guarantee does not cover price");
            state = ReservationState.CONFIRMED;
        }

        void checkIn(LocalDate date) {
            if (state != ReservationState.CONFIRMED)
                throw new IllegalStateException("Only confirmed reservations can check in");
            if (date.isBefore(stay.checkIn()) || !date.isBefore(stay.checkOut()))
                throw new IllegalArgumentException("Check-in date is outside the stay period");
            state = ReservationState.CHECKED_IN;
        }

        void checkOut(LocalDate date) {
            if (state != ReservationState.CHECKED_IN)
                throw new IllegalStateException("Guest must be checked in first");
            if (date.isBefore(stay.checkIn()) || date.isAfter(stay.checkOut()))
                throw new IllegalArgumentException("Checkout date is outside the stay");
            state = ReservationState.COMPLETED;
        }

        double cancel(LocalDate today, double amountPaid) {
            if (state != ReservationState.REQUESTED && state != ReservationState.CONFIRMED)
                throw new IllegalStateException("Cancellation not permitted in this state");
            if (amountPaid < 0) throw new IllegalArgumentException("Invalid amount paid");

            // Simple illustrative policy: charge cancellation fee, never refund negative.
            double refund = Math.max(0, amountPaid - cancellationFee);
            state = ReservationState.CANCELLED;
            return refund;
        }

        ReservationState state() { return state; }
        String id() { return id; }
        RoomIdentifier roomId() { return roomId; }
        StayPeriod stay() { return stay; }
        Guest guest() { return guest; }
        double price() { return price; }
        String currency() { return currency; }

        @Override public String toString() {
            return id + " | Room " + roomId.value() + " | " + stay
                    + " | " + state + " | " + price + " " + currency;
        }
    }

    // RoomSchedule is the consistency boundary for a room's active reservations.
    static class RoomSchedule {
        private final RoomIdentifier roomId;
        private final List<Reservation> reservations = new ArrayList<>();

        RoomSchedule(RoomIdentifier roomId) {
            this.roomId = Objects.requireNonNull(roomId);
        }

        synchronized boolean reserve(Reservation reservation) {
            if (!roomId.equals(reservation.roomId()))
                throw new IllegalArgumentException("Reservation is for another room");
            for (Reservation existing : reservations) {
                if (existing.state() != ReservationState.CANCELLED
                        && existing.state() != ReservationState.COMPLETED
                        && existing.stay().overlaps(reservation.stay())) {
                    return false;
                }
            }
            reservations.add(reservation);
            return true;
        }

        synchronized List<Reservation> allReservations() {
            return List.copyOf(reservations);
        }
    }

    public static void main(String[] args) {
        Guest guest = new Guest("G101", "Sarveswara");
        RoomIdentifier room = new RoomIdentifier("R-101");
        RoomSchedule schedule = new RoomSchedule(room);

        StayPeriod stay1 = new StayPeriod(
                LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12));
        StayPeriod stay2 = new StayPeriod(
                LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 15));
        StayPeriod stay3 = new StayPeriod(
                LocalDate.of(2026, 12, 11), LocalDate.of(2026, 12, 14));

        Reservation r1 = new Reservation("RES-1", guest, room, stay1,
                5000, "INR", 500);
        Reservation r2 = new Reservation("RES-2", guest, room, stay2,
                7000, "INR", 500);
        Reservation r3 = new Reservation("RES-3", guest, room, stay3,
                6000, "INR", 500);

        System.out.println("Reserve 1: " + schedule.reserve(r1)); // true
        System.out.println("Reserve 2: " + schedule.reserve(r2)); // true (touching ranges)
        System.out.println("Reserve 3: " + schedule.reserve(r3)); // false (overlap)

        r1.confirm(new PaymentGuarantee("PAY-001", 5000));
        r1.checkIn(LocalDate.of(2026, 12, 10));
        r1.checkOut(LocalDate.of(2026, 12, 12));
        System.out.println("Reservation 1 final state: " + r1.state());

        Reservation cancelBooking = new Reservation("RES-4", guest, room,
                new StayPeriod(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22)),
                4000, "INR", 600);
        schedule.reserve(cancelBooking);
        cancelBooking.confirm(new PaymentGuarantee("PAY-004", 4000));
        double refund = cancelBooking.cancel(LocalDate.of(2026, 12, 1), 4000);
        System.out.println("Cancellation refund: " + refund + " INR");
        System.out.println("Reservation 4 state: " + cancelBooking.state());

        // Invalid stay example (will throw):
        // new StayPeriod(LocalDate.of(2026, 12, 12), LocalDate.of(2026, 12, 10));
    }
}
