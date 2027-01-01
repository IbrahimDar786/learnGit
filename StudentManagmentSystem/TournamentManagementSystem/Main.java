import java.time.LocalDateTime;
import java.util.Collections;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.now();
        TournamentService service = new TournamentService();

        Student student = new Student("S001", "Jordan Davis", "2026", "Computer Science", "Beginner");
        Tournament tournament = new Tournament(
                "T001",
                "Logic League: The Grand Final",
                now.plusDays(7),
                now.plusDays(3),
                now.plusDays(8),
                Collections.singleton("2026"),
                Collections.singleton("Computer Science"),
                Collections.singleton("Beginner"));

        service.addStudent(student);
        service.addTournament(tournament);

        System.out.println("Eligible upcoming tournaments: "
                + service.getUpcomingTournaments(student, now).size());

        service.enroll(student, tournament, now);
        System.out.println("My tournaments: " + service.getMyTournaments(student).size());
        System.out.println("Tournament status: " + tournament.getStatus(now));
    }
}
