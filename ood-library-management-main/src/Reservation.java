import java.time.LocalDate;

/** A member's request for a title. It holds a specific copy once it is Ready. */
final class Reservation {
    private static int nextId = 1;

    private final String reservationId;
    private final Member member;
    private final CatalogItem item;
    private final LocalDate requestDate;
    private LocalDate pickupDeadline;
    private ReservationStatus status = ReservationStatus.WAITING;
    private ItemCopy heldCopy;

    Reservation(Member member, CatalogItem item, LocalDate requestDate) {
        this.reservationId = "R" + nextId++;
        this.member = member;
        this.item = item;
        this.requestDate = requestDate;
    }

    /** The reservation sets its own status and its 3-day pickup deadline. */
    void markReady(ItemCopy copy, LocalDate today) {
        if (status != ReservationStatus.WAITING) {
            throw new IllegalStateException("Reservation " + reservationId + " is not waiting");
        }
        heldCopy = copy;
        pickupDeadline = today.plusDays(3);
        status = ReservationStatus.READY;
    }

    void fulfill() {
        if (status != ReservationStatus.READY) {
            throw new IllegalStateException("Reservation " + reservationId + " is not ready");
        }
        status = ReservationStatus.FULFILLED;
        heldCopy = null;
    }

    int getQueuePosition() { return item.queuePosition(this); }

    /** Waiting or Ready reservations still count; finished ones stay in the queue as history. */
    boolean isOpen() { return status == ReservationStatus.WAITING || status == ReservationStatus.READY; }

    String getReservationId() { return reservationId; }
    Member getMember() { return member; }
    CatalogItem getItem() { return item; }
    LocalDate getRequestDate() { return requestDate; }
    LocalDate getPickupDeadline() { return pickupDeadline; }
    ReservationStatus getStatus() { return status; }
    ItemCopy getHeldCopy() { return heldCopy; }
}
