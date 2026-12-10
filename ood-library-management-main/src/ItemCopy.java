import java.time.LocalDate;

/** One physical copy of a CatalogItem. */
final class ItemCopy {
    private final String copyId;
    private final CatalogItem item;
    private CopyStatus status = CopyStatus.AVAILABLE;
    private Loan currentLoan;
    private Reservation heldFor;

    ItemCopy(String copyId, CatalogItem item) {
        this.copyId = copyId;
        this.item = item;
    }

    /** Information Expert: the copy knows its status and who it is held for. */
    void checkAvailableFor(Member member) {
        if (status == CopyStatus.AVAILABLE) return;
        if (status == CopyStatus.ON_HOLD && heldFor.getMember() == member) return;
        throw new LibraryException("Copy " + copyId + " is not available to this member");
    }

    void checkOut(Loan loan) {
        if (heldFor != null) heldFor.fulfill();
        heldFor = null;
        currentLoan = loan;
        status = CopyStatus.ON_LOAN;
    }

    /** Figure 7.2. The copy closes its own loan; the Loan decides Returned or ReturnedLate. */
    Loan checkIn(String memberId, LocalDate today) {
        if (status != CopyStatus.ON_LOAN || !currentLoan.getMember().getMemberId().equals(memberId)) {
            throw new LibraryException("Member " + memberId + " does not have copy " + copyId + " on loan");
        }
        Loan loan = currentLoan;
        loan.close(today);
        currentLoan = null;
        return loan;
    }

    void holdFor(Reservation r) {
        heldFor = r;
        status = CopyStatus.ON_HOLD;
    }

    void makeAvailable() {
        heldFor = null;
        status = CopyStatus.AVAILABLE;
    }

    String getCopyId() { return copyId; }
    CatalogItem getItem() { return item; }
    CopyStatus getStatus() { return status; }
    Loan getCurrentLoan() { return currentLoan; }
}
