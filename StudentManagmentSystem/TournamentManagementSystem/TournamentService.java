import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class TournamentService {
    private final ArrayList<Student> students = new ArrayList<>();
    private final ArrayList<Tournament> tournaments = new ArrayList<>();

    public void addStudent(Student student) {
        Objects.requireNonNull(student, "student");
        for (Student existing : students) {
            if (existing.getId().equals(student.getId())) {
                throw new IllegalArgumentException("A student with this id is already registered.");
            }
        }
        students.add(student);
    }

    public void addTournament(Tournament tournament) {
        Objects.requireNonNull(tournament, "tournament");
        for (Tournament existing : tournaments) {
            if (existing.getId().equals(tournament.getId())) {
                throw new IllegalArgumentException("A tournament with this id is already registered.");
            }
        }
        tournaments.add(tournament);
    }

    public TournamentEnrollment enroll(Student student, Tournament tournament, LocalDateTime at) {
        requireRegistered(student, tournament);
        Objects.requireNonNull(at, "at");
        if (!tournament.isEligible(student)) {
            throw new IllegalArgumentException("Student is not eligible for this tournament.");
        }
        if (!tournament.isAcceptingEnrollmentsAt(at)) {
            throw new IllegalStateException("Tournament enrollment is closed.");
        }
        if (student.isEnrolledIn(tournament)) {
            throw new IllegalStateException("Student is already enrolled in this tournament.");
        }

        TournamentEnrollment enrollment = new TournamentEnrollment(student, tournament, at);
        student.addEnrollment(enrollment);
        tournament.addEnrollment(enrollment);
        return enrollment;
    }

    public TournamentResult recordResult(
            TournamentEnrollment enrollment,
            int rank,
            double score,
            LocalDateTime at) {
        Objects.requireNonNull(enrollment, "enrollment");
        Objects.requireNonNull(at, "at");
        requireRegistered(enrollment.getStudent(), enrollment.getTournament());
        if (!enrollment.getTournament().getEnrollments().contains(enrollment)
                || !enrollment.getStudent().getEnrollments().contains(enrollment)) {
            throw new IllegalArgumentException("Enrollment does not belong to this tournament service.");
        }
        if (enrollment.getTournament().getStatus(at) != Tournament.Status.COMPLETED) {
            throw new IllegalStateException("Results can only be recorded after the tournament ends.");
        }
        if (enrollment.getResult() != null) {
            throw new IllegalStateException("A result has already been recorded for this enrollment.");
        }

        TournamentResult result = new TournamentResult(enrollment, rank, score, at);
        enrollment.setResult(result);
        return result;
    }

    public List<Tournament> getUpcomingTournaments(Student student, LocalDateTime at) {
        requireRegistered(student);
        Objects.requireNonNull(at, "at");
        ArrayList<Tournament> matches = new ArrayList<>();
        for (Tournament tournament : tournaments) {
            if (tournament.getStatus(at) == Tournament.Status.UPCOMING
                    && tournament.isEligible(student)
                    && !student.isEnrolledIn(tournament)) {
                matches.add(tournament);
            }
        }
        return immutableCopy(matches);
    }

    public List<TournamentEnrollment> getMyTournaments(Student student) {
        requireRegistered(student);
        return student.getEnrollments();
    }

    public List<Tournament> getMissedTournaments(Student student, LocalDateTime at) {
        requireRegistered(student);
        Objects.requireNonNull(at, "at");
        ArrayList<Tournament> matches = new ArrayList<>();
        for (Tournament tournament : tournaments) {
            if (tournament.getStatus(at) == Tournament.Status.COMPLETED
                    && tournament.isEligible(student)
                    && !student.isEnrolledIn(tournament)) {
                matches.add(tournament);
            }
        }
        return immutableCopy(matches);
    }

    private void requireRegistered(Student student, Tournament tournament) {
        requireRegistered(student);
        Objects.requireNonNull(tournament, "tournament");
        if (!tournaments.contains(tournament)) {
            throw new IllegalArgumentException("Tournament is not registered with this service.");
        }
    }

    private void requireRegistered(Student student) {
        Objects.requireNonNull(student, "student");
        if (!students.contains(student)) {
            throw new IllegalArgumentException("Student is not registered with this service.");
        }
    }

    private static <T> List<T> immutableCopy(List<T> values) {
        return Collections.unmodifiableList(new ArrayList<>(values));
    }
}
