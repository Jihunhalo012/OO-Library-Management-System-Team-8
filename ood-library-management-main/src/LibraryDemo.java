import java.time.Clock;

/** Console program that calls the controllers the way a user interface would. */
public final class LibraryDemo {
    private LibraryDemo() {}

    public static void main(String[] args) {
        Catalog catalog = new Catalog();
        MemberRegistry members = new MemberRegistry();
        NotificationService notifier = r -> System.out.printf(
            "Notify %s: copy %s of \"%s\" is ready until %s%n",
            r.getMember().getName(), r.getHeldCopy().getCopyId(), r.getItem().getTitle(), r.getPickupDeadline());
        Clock clock = Clock.systemDefaultZone();
        CirculationController circulation = new CirculationController(catalog, members, notifier, clock);
        ReservationController reservations = new ReservationController(catalog, members, notifier, clock);

        members.addMember(new Member("A", "Alice", "alice@example.com"));
        members.addMember(new Member("B", "Bob", "bob@example.com"));
        CatalogItem dune = new Book("title-1", "Dune", "Frank Herbert");
        dune.addCopy("copy-1");
        catalog.addItem(dune);

        Loan loan = circulation.borrowItem("A", "copy-1");
        System.out.println("Alice borrowed copy-1, due " + loan.getDueDate());

        Reservation hold = reservations.reserveItem("B", "title-1");
        System.out.println("Bob reserved Dune: " + hold.getStatus() + ", queue position " + hold.getQueuePosition());

        circulation.returnItem("A", "copy-1");
        System.out.println("After Alice returns it, Bob's reservation is " + hold.getStatus());

        circulation.borrowItem("B", "copy-1");
        System.out.println("Bob borrowed copy-1; his reservation is " + hold.getStatus());

        try {
            reservations.reserveItem("A", "title-1");
            reservations.reserveItem("A", "title-1");
        } catch (LibraryException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}
