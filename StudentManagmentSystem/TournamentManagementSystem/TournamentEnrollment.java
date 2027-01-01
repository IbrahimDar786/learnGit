import java.time.LocalDateTime;
import java.util.Objects;

public final class TournamentEnrollment {
    private final Student student;
    private final Tournament tournament;
    private final LocalDateTime enrolledAt;
    private TournamentResult result;

    TournamentEnrollment(Student student, Tournament tournament, LocalDateTime enrolledAt) {
        this.student = Objects.requireNonNull(student, "student");
        this.tournament = Objects.requireNonNull(tournament, "tournament");
        this.enrolledAt = Objects.requireNonNull(enrolledAt, "enrolledAt");
    }

    public Student getStudent() {
        return student;
    }

    public Tournament getTournament() {
        return tournament;
    }

    public LocalDateTime getEnrolledAt() {
        return enrolledAt;
    }

    public TournamentResult getResult() {
        return result;
    }

    void setResult(TournamentResult result) {
        Objects.requireNonNull(result, "result");
        if (this.result != null) {
            throw new IllegalStateException("A result has already been recorded for this enrollment.");
        }
        this.result = result;
    }
}
