import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** A title in the catalog. It owns its copies and its reservation queue. */
abstract class CatalogItem {
    private final String catalogId;
    private final String title;
    private final String creator;
    private final List<ItemCopy> copies = new ArrayList<>();
    private final ReservationQueue queue = new ReservationQueue();

    CatalogItem(String catalogId, String title, String creator) {
        this.catalogId = catalogId;
        this.title = title;
        this.creator = creator;
    }

    /** Each subclass returns its own type (Polymorphism). */
    abstract String getItemType();

    /** Creator: the item owns its copies, so it creates them. */
    ItemCopy addCopy(String copyId) {
        ItemCopy copy = new ItemCopy(copyId, this);
        copies.add(copy);
        return copy;
    }

    boolean hasAvailableCopy() {
        return copies.stream().anyMatch(c -> c.getStatus() == CopyStatus.AVAILABLE);
    }

    /** Figure 7.4. Creator: the item holds the queue, so it creates the Reservation. */
    Reservation reserve(Member member, LocalDate today) {
        checkNoCopyAvailable();
        member.checkCanReserve(this, today);
        Reservation reservation = new Reservation(member, this, today);
        queue.add(reservation);
        member.addReservation(reservation);
        return reservation;
    }

    /** Figure 7.3. Gives a freed copy to the next waiting reservation, or makes it available. */
    Reservation releaseCopy(ItemCopy copy, LocalDate today) {
        Reservation next = queue.nextWaiting();
        if (next != null) {
            next.markReady(copy, today);
            copy.holdFor(next);
        } else {
            copy.makeAvailable();
        }
        return next;
    }

    int queuePosition(Reservation r) { return queue.positionOf(r); }

    private void checkNoCopyAvailable() {
        if (copies.isEmpty() || hasAvailableCopy()) {
            throw new LibraryException("A copy is available, so you can borrow it instead of reserving");
        }
    }

    String getCatalogId() { return catalogId; }
    String getTitle() { return title; }
    String getCreator() { return creator; }
    List<ItemCopy> getCopies() { return List.copyOf(copies); }
}
