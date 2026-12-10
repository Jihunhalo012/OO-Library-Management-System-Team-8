import java.time.LocalDate;

/** Records one member borrowing one copy. */
final class Loan {
    private static int nextId = 1;

    private final String loanId;
    private final Member member;
    private final ItemCopy copy;
    private final LocalDate checkoutDate;
    private final LocalDate dueDate;
    private LocalDate returnDate;
    private LoanStatus status = LoanStatus.ACTIVE;

    Loan(Member member, ItemCopy copy, LocalDate checkoutDate, LocalDate dueDate) {
        this.loanId = "L" + nextId++;
        this.member = member;
        this.copy = copy;
        this.checkoutDate = checkoutDate;
        this.dueDate = dueDate;
    }

    /** Overdue is calculated from the due date, not stored. */
    boolean isOverdue(LocalDate today) {
        return status == LoanStatus.ACTIVE && today.isAfter(dueDate);
    }

    void close(LocalDate today) {
        if (status != LoanStatus.ACTIVE) throw new LibraryException("Loan " + loanId + " is already closed");
        returnDate = today;
        status = today.isAfter(dueDate) ? LoanStatus.RETURNED_LATE : LoanStatus.RETURNED;
    }

    String getLoanId() { return loanId; }
    Member getMember() { return member; }
    ItemCopy getCopy() { return copy; }
    LocalDate getCheckoutDate() { return checkoutDate; }
    LocalDate getDueDate() { return dueDate; }
    LocalDate getReturnDate() { return returnDate; }
    LoanStatus getStatus() { return status; }
}
