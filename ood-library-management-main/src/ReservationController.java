import java.time.Clock;
import java.time.LocalDate;

/**
 * Controller for Reserve Item. Cancel Reservation and Process Expired Holds
 * are designed (Figures 7.5 and 7.6) but not implemented.
 */
final class ReservationController {
    private final Catalog catalog;
    private final MemberRegistry members;
    private final NotificationService notifier;
    private final Clock clock;

    ReservationController(Catalog catalog, MemberRegistry members, NotificationService notifier, Clock clock) {
        this.catalog = catalog;
        this.members = members;
        this.notifier = notifier;
        this.clock = clock;
    }

    /** Figure 7.4 */
    Reservation reserveItem(String memberId, String catalogId) {
        LocalDate today = LocalDate.now(clock);
        Member member = members.findMember(memberId);
        CatalogItem item = catalog.findItem(catalogId);
        return item.reserve(member, today);
    }
}
