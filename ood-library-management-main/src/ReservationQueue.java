import java.util.ArrayList;
import java.util.List;

/** Keeps a title's reservations in first come, first served order. */
final class ReservationQueue {
    private final List<Reservation> reservations = new ArrayList<>();

    void add(Reservation r) { reservations.add(r); }

    Reservation nextWaiting() {
        for (Reservation r : reservations) {
            if (r.getStatus() == ReservationStatus.WAITING) return r;
        }
        return null;
    }

    /** 1-based position among the reservations that are still waiting. */
    int positionOf(Reservation r) {
        int position = 0;
        for (Reservation each : reservations) {
            if (each.getStatus() == ReservationStatus.WAITING) position++;
            if (each == r) return each.getStatus() == ReservationStatus.WAITING ? position : 0;
        }
        throw new IllegalArgumentException("Reservation is not in this queue");
    }
}
