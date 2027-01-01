import java.time.LocalDateTime;
import java.util.Objects;

public final class TournamentResult {
    private final TournamentEnrollment enrollment;
    private final int rank;
    private final double score;
    private final LocalDateTime recordedAt;

    TournamentResult(TournamentEnrollment enrollment, int rank, double score, LocalDateTime recordedAt) {
        this.enrollment = Objects.requireNonNull(enrollment, "enrollment");
        this.recordedAt = Objects.requireNonNull(recordedAt, "recordedAt");
        if (rank < 1) {
            throw new IllegalArgumentException("Rank must be at least 1.");
        }
        if (!Double.isFinite(score) || score < 0) {
            throw new IllegalArgumentException("Score must be a finite, non-negative number.");
        }
        this.rank = rank;
        this.score = score;
    }

    public TournamentEnrollment getEnrollment() {
        return enrollment;
    }

    public int getRank() {
        return rank;
    }

    public double getScore() {
        return score;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }
}
