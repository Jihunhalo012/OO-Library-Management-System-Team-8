import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/** End-to-end tests that drive the controllers, the way the UI would. Run with ./run.sh test */
public final class LibraryEndToEndTest {
    private static int passed = 0;

    public static void main(String[] args) {
        run("FIFO reservation queue and hold handoff", LibraryEndToEndTest::fifoQueueAndHoldHandoff);
        run("Due dates by item type and borrow limit", LibraryEndToEndTest::dueDatesAndBorrowLimit);
        run("Overdue blocks borrowing; late return recorded", LibraryEndToEndTest::overdueAndLateReturn);
        run("Reservation rules", LibraryEndToEndTest::reservationRules);
        run("Suspended member is rejected", LibraryEndToEndTest::suspendedMember);
        run("Invalid return and unknown IDs", LibraryEndToEndTest::invalidOperations);
        System.out.println("PASS: " + passed + " end-to-end scenarios");
    }

    private static void fifoQueueAndHoldHandoff() {
        Fixture f = new Fixture();
        f.book("book", "one");
        Loan loan = f.circulation.borrowItem("A", "one");
        equal(f.clock.today().plusDays(7), loan.getDueDate(), "book due date is 1 week");

        Reservation b = f.reservations.reserveItem("B", "book");
        Reservation c = f.reservations.reserveItem("C", "book");
        equal(1, b.getQueuePosition(), "B is first in the queue");
        equal(2, c.getQueuePosition(), "C is second in the queue");

        f.clock.advance(1);
        equal(LoanStatus.RETURNED, f.circulation.returnItem("A", "one").getStatus(), "on-time return");
        equal(ReservationStatus.READY, b.getStatus(), "first requester gets the hold");
        equal(ReservationStatus.WAITING, c.getStatus(), "second requester still waits");
        equal(1, c.getQueuePosition(), "C moves up to first");
        equal(CopyStatus.ON_HOLD, f.catalog.findCopy("one").getStatus(), "copy is on hold");
        equal(f.clock.today().plusDays(3), b.getPickupDeadline(), "3-day pickup deadline");
        equal(List.of("B:one"), f.notices, "B is notified");

        reject("not available to this member", () -> f.circulation.borrowItem("C", "one"));
        f.circulation.borrowItem("B", "one");
        equal(ReservationStatus.FULFILLED, b.getStatus(), "B's hold is fulfilled");
        equal(CopyStatus.ON_LOAN, f.catalog.findCopy("one").getStatus(), "held copy is now on loan");

        f.circulation.returnItem("B", "one");
        equal(ReservationStatus.READY, c.getStatus(), "C gets the next hold");
        equal(List.of("B:one", "C:one"), f.notices, "one notice per handoff");

        f.circulation.borrowItem("C", "one");
        f.circulation.returnItem("C", "one");
        equal(CopyStatus.AVAILABLE, f.catalog.findCopy("one").getStatus(), "available when nobody waits");
    }

    private static void dueDatesAndBorrowLimit() {
        Fixture f = new Fixture();
        CatalogItem audio = new Audiobook("audio", "Audio Title", "Narrator");
        CatalogItem dvd = new DVD("dvd", "Movie Title", "Director");
        for (int i = 1; i <= 3; i++) audio.addCopy("copy-" + i);
        for (int i = 4; i <= 6; i++) dvd.addCopy("copy-" + i);
        f.catalog.addItem(audio);
        f.catalog.addItem(dvd);

        Loan audioLoan = f.circulation.borrowItem("A", "copy-1");
        equal(f.clock.today().plusDays(14), audioLoan.getDueDate(), "audiobook due date is 2 weeks");
        equal(CopyStatus.AVAILABLE, f.catalog.findCopy("copy-2").getStatus(), "other copies stay available");
        for (int i = 2; i <= 5; i++) f.circulation.borrowItem("A", "copy-" + i);
        equal(f.clock.today().plusDays(21), f.catalog.findCopy("copy-5").getCurrentLoan().getDueDate(),
            "DVD due date is 3 weeks");
        reject("Borrow limit of 5", () -> f.circulation.borrowItem("A", "copy-6"));

        f.circulation.returnItem("A", "copy-1");
        f.circulation.borrowItem("A", "copy-6");
    }

    private static void overdueAndLateReturn() {
        Fixture f = new Fixture();
        CatalogItem book = f.book("book", "one");
        book.addCopy("two");
        f.circulation.borrowItem("A", "one");
        f.clock.advance(8);
        reject("overdue item", () -> f.circulation.borrowItem("A", "two"));
        Loan loan = f.circulation.returnItem("A", "one");
        equal(LoanStatus.RETURNED_LATE, loan.getStatus(), "late return status");
        equal(f.clock.today(), loan.getReturnDate(), "return date recorded");
        f.circulation.borrowItem("A", "two");
    }

    private static void reservationRules() {
        Fixture f = new Fixture();
        f.book("book", "one");
        reject("A copy is available", () -> f.reservations.reserveItem("B", "book"));
        f.circulation.borrowItem("A", "one");
        reject("already have this item borrowed", () -> f.reservations.reserveItem("A", "book"));
        f.reservations.reserveItem("B", "book");
        reject("already have a reservation", () -> f.reservations.reserveItem("B", "book"));
    }

    private static void suspendedMember() {
        Fixture f = new Fixture();
        f.book("book", "one");
        f.members.findMember("A").setStatus(MembershipStatus.SUSPENDED);
        reject("membership is not active", () -> f.circulation.borrowItem("A", "one"));
        f.circulation.borrowItem("B", "one");
        reject("membership is not active", () -> f.reservations.reserveItem("A", "book"));
    }

    private static void invalidOperations() {
        Fixture f = new Fixture();
        f.book("book", "one");
        f.circulation.borrowItem("A", "one");
        reject("does not have copy one on loan", () -> f.circulation.returnItem("B", "one"));
        reject("Unknown member", () -> f.circulation.borrowItem("Z", "one"));
        reject("Unknown copy", () -> f.circulation.borrowItem("A", "missing"));
        reject("Unknown item", () -> f.reservations.reserveItem("A", "missing"));
    }

    // ---------- test helpers ----------

    private static final class Fixture {
        final TestClock clock = new TestClock();
        final List<String> notices = new ArrayList<>();
        final Catalog catalog = new Catalog();
        final MemberRegistry members = new MemberRegistry();
        final NotificationService notifier =
            r -> notices.add(r.getMember().getMemberId() + ":" + r.getHeldCopy().getCopyId());
        final CirculationController circulation = new CirculationController(catalog, members, notifier, clock);
        final ReservationController reservations = new ReservationController(catalog, members, notifier, clock);

        Fixture() {
            for (String id : List.of("A", "B", "C")) members.addMember(new Member(id, "Member " + id, id + "@example.com"));
        }

        CatalogItem book(String catalogId, String copyId) {
            CatalogItem book = new Book(catalogId, "Title " + catalogId, "Author");
            book.addCopy(copyId);
            catalog.addItem(book);
            return book;
        }
    }

    private static void run(String name, Runnable scenario) {
        scenario.run();
        passed++;
        System.out.println("  ok - " + name);
    }

    private static void reject(String expected, Runnable operation) {
        try {
            operation.run();
        } catch (LibraryException e) {
            if (e.getMessage().contains(expected)) return;
            throw new AssertionError("Expected '" + expected + "' but got '" + e.getMessage() + "'", e);
        }
        throw new AssertionError("Expected rejection: " + expected);
    }

    private static void equal(Object expected, Object actual, String context) {
        if (!expected.equals(actual)) throw new AssertionError(context + ": expected " + expected + ", got " + actual);
    }

    private static final class TestClock extends Clock {
        private LocalDate date = LocalDate.of(2026, 1, 10);
        LocalDate today() { return date; }
        void advance(int days) { date = date.plusDays(days); }
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return Clock.fixed(instant(), zone); }
        @Override public Instant instant() { return date.atStartOfDay().toInstant(ZoneOffset.UTC); }
    }
}
