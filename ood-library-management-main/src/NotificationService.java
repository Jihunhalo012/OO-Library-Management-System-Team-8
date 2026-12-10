/** Tells a member that a reserved copy is ready. Only the controllers call it. */
@FunctionalInterface
interface NotificationService {
    void notifyHoldReady(Reservation r);
}
