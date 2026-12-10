# Library Management System: partial implementation

In-memory Java implementation of three core use cases from our design: Borrow Item, Return Item, and Reserve Item. There is no GUI or database. `LibraryDemo` calls the controllers the way a user interface would.

## Run

Use Java 17 or newer. No external dependencies.

```sh
./run.sh demo
./run.sh test
```

## From design to code

Every class in the design class diagram (Section 8) that the three use cases need has its own file in `src/`.

| Use case | UML figure | Entry point | What happens |
| --- | --- | --- | --- |
| Borrow Item | 7.1 | `CirculationController.borrowItem(memberId, copyId)` | `Member.borrow` calls `checkCanBorrow`, `ItemCopy.checkAvailableFor`, `LoanPolicy.getInstance().dueDateFor`, creates the `Loan`, then calls `ItemCopy.checkOut`. |
| Return Item | 7.2, 7.3 | `CirculationController.returnItem(memberId, copyId)` | `ItemCopy.checkIn` closes the `Loan`; `CatalogItem.releaseCopy` holds the copy for the next waiting `Reservation` or makes it available; the controller calls `NotificationService.notifyHoldReady`. |
| Reserve Item | 7.4 | `ReservationController.reserveItem(memberId, catalogId)` | `CatalogItem.reserve` checks that no copy is available, calls `Member.checkCanReserve`, creates the `Reservation`, and adds it to its `ReservationQueue`. |

Design decisions visible in the code:

- **Controller:** controllers only find objects in `Catalog` and `MemberRegistry` and delegate.
- **Information Expert / Creator:** `Member` checks its own rules and creates `Loan`; `CatalogItem` creates `Reservation` and its own `ItemCopy` objects.
- **Polymorphism:** `Book`, `Audiobook`, and `DVD` override `getItemType()`.
- **Singleton:** `LoanPolicy` keeps every loan period (7, 14, 21 days) in one map.
- **Testability:** controllers get a `Clock`, so tests can set the date.

## Not implemented

Search Catalog, Cancel Reservation, and Process Expired Holds are designed (Figures 7.5 and 7.6) but not coded. Because Process Expired Holds is not implemented, a Ready hold stays on hold until the member borrows it.
