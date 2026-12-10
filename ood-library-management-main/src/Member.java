import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** A registered library member. Checks its own borrowing and reserving rules. */
final class Member {
    private final String memberId;
    private final String name;
    private final String email;
    private MembershipStatus status = MembershipStatus.ACTIVE;
    private final int borrowLimit = 5;
    private final List<Loan> loans = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();

    Member(String memberId, String name, String email) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
    }

    /** Figure 7.1. Creator: a member records its loans, so it creates the Loan. */
    Loan borrow(ItemCopy copy, LocalDate today) {
        checkCanBorrow(today);
        copy.checkAvailableFor(this);
        LocalDate due = LoanPolicy.getInstance().dueDateFor(copy, today);
        Loan loan = new Loan(this, copy, today, due);
        copy.checkOut(loan);
        loans.add(loan);
        return loan;
    }

    void checkCanBorrow(LocalDate today) {
        checkActive();
        if (hasOverdueLoan(today)) throw new LibraryException("You have an overdue item");
        long active = loans.stream().filter(l -> l.getStatus() == LoanStatus.ACTIVE).count();
        if (active >= borrowLimit) throw new LibraryException("Borrow limit of " + borrowLimit + " reached");
    }

    void checkCanReserve(CatalogItem item, LocalDate today) {
        checkActive();
        if (hasOverdueLoan(today)) throw new LibraryException("You have an overdue item");
        boolean borrowing = loans.stream()
            .anyMatch(l -> l.getStatus() == LoanStatus.ACTIVE && l.getCopy().getItem() == item);
        if (borrowing) throw new LibraryException("You already have this item borrowed");
        boolean reserved = reservations.stream().anyMatch(r -> r.getItem() == item && r.isOpen());
        if (reserved) throw new LibraryException("You already have a reservation for this item");
    }

    boolean hasOverdueLoan(LocalDate today) {
        return loans.stream().anyMatch(l -> l.isOverdue(today));
    }

    void addReservation(Reservation r) { reservations.add(r); }

    private void checkActive() {
        if (status != MembershipStatus.ACTIVE) throw new LibraryException("Your membership is not active");
    }

    String getMemberId() { return memberId; }
    String getName() { return name; }
    String getEmail() { return email; }
    MembershipStatus getStatus() { return status; }
    void setStatus(MembershipStatus status) { this.status = status; }
    int getBorrowLimit() { return borrowLimit; }
    List<Loan> getLoans() { return List.copyOf(loans); }
    List<Reservation> getReservations() { return List.copyOf(reservations); }
}
