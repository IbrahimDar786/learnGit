import java.time.LocalDateTime;
import java.util.Collections;
// To run locally from that directory: javac -d out *.java, then java -cp out TournamentServiceTest or java -cp out Main.
public final class TournamentServiceTest {
    private TournamentServiceTest() {
    }

    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.of(2027, 1, 1, 10, 0);
        TournamentService service = new TournamentService();
        Student eligibleStudent = new Student("S001", "Jordan Davis", "2026", "Computer Science", "Beginner");
        Student ineligibleStudent = new Student("S002", "Alex Kim", "2025", "Mathematics", "Advanced");
        Tournament upcoming = tournament(
                "T001", now.plusDays(7), now.plusDays(3), now.plusDays(8));
        Tournament missed = tournament(
                "T002", now.minusDays(10), now.minusDays(11), now.minusDays(9));
        Tournament closed = tournament(
                "T003", now.plusDays(2), now.minusDays(1), now.plusDays(3));

        service.addStudent(eligibleStudent);
        service.addStudent(ineligibleStudent);
        service.addTournament(upcoming);
        service.addTournament(missed);
        service.addTournament(closed);

        check(upcoming.isEligible(eligibleStudent), "Eligible student should match all criteria.");
        check(!upcoming.isEligible(ineligibleStudent), "A student outside the criteria must be ineligible.");
        check(upcoming.getStatus(now) == Tournament.Status.UPCOMING, "Future tournament status.");
        check(upcoming.getStatus(now.plusDays(7)) == Tournament.Status.IN_PROGRESS, "Active tournament status.");
        check(upcoming.getStatus(now.plusDays(8)) == Tournament.Status.COMPLETED, "Completed tournament status.");
        check(service.getUpcomingTournaments(eligibleStudent, now).size() == 2,
                "Upcoming list should include eligible, not-yet-enrolled tournaments.");
        check(service.getMissedTournaments(eligibleStudent, now).size() == 1,
                "Missed list should include eligible completed tournaments.");

        TournamentEnrollment enrollment = service.enroll(eligibleStudent, upcoming, now);
        check(service.getMyTournaments(eligibleStudent).size() == 1, "Enrollment should appear in My Tournaments.");
        check(service.getUpcomingTournaments(eligibleStudent, now).size() == 1,
                "Enrolled tournament should be removed from Upcoming.");
        expect(IllegalStateException.class, () -> service.enroll(eligibleStudent, upcoming, now));
        expect(IllegalArgumentException.class, () -> service.enroll(ineligibleStudent, upcoming, now));
        expect(IllegalStateException.class, () -> service.enroll(eligibleStudent, closed, now));
        expect(IllegalStateException.class, () -> service.recordResult(enrollment, 1, 100, now));

        LocalDateTime resultTime = upcoming.getEndsAt().plusMinutes(1);
        TournamentResult result = service.recordResult(enrollment, 1, 100, resultTime);
        check(result.getRank() == 1 && result.getScore() == 100, "Result should retain rank and score.");
        expect(IllegalStateException.class,
                () -> service.recordResult(enrollment, 2, 80, resultTime));

        System.out.println("TournamentServiceTest passed.");
    }

    private static Tournament tournament(
            String id,
            LocalDateTime startsAt,
            LocalDateTime deadline,
            LocalDateTime endsAt) {
        return new Tournament(
                id,
                "Tournament " + id,
                startsAt,
                deadline,
                endsAt,
                Collections.singleton("2026"),
                Collections.singleton("Computer Science"),
                Collections.singleton("Beginner"));
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expect(Class<? extends RuntimeException> expected, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException exception) {
            if (expected.isInstance(exception)) {
                return;
            }
            throw new AssertionError("Expected " + expected.getSimpleName()
                    + " but got " + exception.getClass().getSimpleName(), exception);
        }
        throw new AssertionError("Expected " + expected.getSimpleName() + " to be thrown.");
    }
}
