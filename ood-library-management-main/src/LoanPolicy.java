import java.time.LocalDate;
import java.util.Map;

/** Singleton that keeps every loan period in one place (High Cohesion, Low Coupling). */
final class LoanPolicy {
    private static final LoanPolicy INSTANCE = new LoanPolicy();

    private final Map<String, Integer> loanDays = Map.of(
        "BOOK", 7,
        "AUDIOBOOK", 14,
        "DVD", 21);

    private LoanPolicy() {}

    static LoanPolicy getInstance() { return INSTANCE; }

    LocalDate dueDateFor(ItemCopy copy, LocalDate from) {
        String type = copy.getItem().getItemType();
        Integer days = loanDays.get(type);
        if (days == null) throw new LibraryException("No loan period for item type " + type);
        return from.plusDays(days);
    }
}
