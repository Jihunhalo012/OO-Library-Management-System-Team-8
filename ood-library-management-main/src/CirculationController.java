import java.time.Clock;
import java.time.LocalDate;

/** Controller for Borrow Item and Return Item. It finds the objects and delegates. */
final class CirculationController {
    private final Catalog catalog;
    private final MemberRegistry members;
    private final NotificationService notifier;
    private final Clock clock;

    CirculationController(Catalog catalog, MemberRegistry members, NotificationService notifier, Clock clock) {
        this.catalog = catalog;
        this.members = members;
        this.notifier = notifier;
        this.clock = clock;
    }

    /** Figure 7.1 */
    Loan borrowItem(String memberId, String copyId) {
        LocalDate today = LocalDate.now(clock);
        Member member = members.findMember(memberId);
        ItemCopy copy = catalog.findCopy(copyId);
        return member.borrow(copy, today);
    }

    /** Figure 7.2 */
    Loan returnItem(String memberId, String copyId) {
        LocalDate today = LocalDate.now(clock);
        ItemCopy copy = catalog.findCopy(copyId);
        Loan loan = copy.checkIn(memberId, today);
        CatalogItem item = copy.getItem();
        Reservation next = item.releaseCopy(copy, today);
        if (next != null) {
            notifier.notifyHoldReady(next);
        }
        return loan;
    }
}
