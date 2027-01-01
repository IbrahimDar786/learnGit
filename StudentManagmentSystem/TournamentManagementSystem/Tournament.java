import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class Tournament {
    public enum Status {
        UPCOMING,
        IN_PROGRESS,
        COMPLETED
    }

    private final String id;
    private final String name;
    private final LocalDateTime startsAt;
    private final LocalDateTime enrollmentDeadline;
    private final LocalDateTime endsAt;
    private final Set<String> eligibleBatches;
    private final Set<String> eligibleCourses;
    private final Set<String> eligibleLevels;
    private final ArrayList<TournamentEnrollment> enrollments = new ArrayList<>();

    public Tournament(
            String id,
            String name,
            LocalDateTime startsAt,
            LocalDateTime enrollmentDeadline,
            LocalDateTime endsAt,
            Collection<String> eligibleBatches,
            Collection<String> eligibleCourses,
            Collection<String> eligibleLevels) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.startsAt = Objects.requireNonNull(startsAt, "startsAt");
        this.enrollmentDeadline = Objects.requireNonNull(enrollmentDeadline, "enrollmentDeadline");
        this.endsAt = Objects.requireNonNull(endsAt, "endsAt");
        if (enrollmentDeadline.isAfter(startsAt)) {
            throw new IllegalArgumentException("Enrollment deadline must not be after the start time.");
        }
        if (!endsAt.isAfter(startsAt)) {
            throw new IllegalArgumentException("End time must be after the start time.");
        }
        this.eligibleBatches = immutableRestrictions(eligibleBatches, "eligibleBatches");
        this.eligibleCourses = immutableRestrictions(eligibleCourses, "eligibleCourses");
        this.eligibleLevels = immutableRestrictions(eligibleLevels, "eligibleLevels");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public LocalDateTime getStartsAt() {
        return startsAt;
    }

    public LocalDateTime getEnrollmentDeadline() {
        return enrollmentDeadline;
    }

    public LocalDateTime getEndsAt() {
        return endsAt;
    }

    public List<TournamentEnrollment> getEnrollments() {
        return Collections.unmodifiableList(new ArrayList<>(enrollments));
    }

    public Status getStatus(LocalDateTime at) {
        Objects.requireNonNull(at, "at");
        if (at.isBefore(startsAt)) {
            return Status.UPCOMING;
        }
        if (at.isBefore(endsAt)) {
            return Status.IN_PROGRESS;
        }
        return Status.COMPLETED;
    }

    public boolean isEligible(Student student) {
        Objects.requireNonNull(student, "student");
        return allows(eligibleBatches, student.getBatch())
                && allows(eligibleCourses, student.getCourse())
                && allows(eligibleLevels, student.getLevel());
    }

    public boolean isAcceptingEnrollmentsAt(LocalDateTime at) {
        Objects.requireNonNull(at, "at");
        return at.isBefore(enrollmentDeadline) && getStatus(at) == Status.UPCOMING;
    }

    void addEnrollment(TournamentEnrollment enrollment) {
        Objects.requireNonNull(enrollment, "enrollment");
        for (TournamentEnrollment existing : enrollments) {
            if (existing.getStudent() == enrollment.getStudent()) {
                throw new IllegalStateException("Student is already enrolled in this tournament.");
            }
        }
        enrollments.add(enrollment);
    }

    private static boolean allows(Set<String> restrictions, String value) {
        return restrictions.isEmpty() || restrictions.contains(value);
    }

    private static Set<String> immutableRestrictions(Collection<String> values, String fieldName) {
        Objects.requireNonNull(values, fieldName);
        Set<String> copy = new HashSet<>();
        for (String value : values) {
            copy.add(requireText(value, fieldName + " entry"));
        }
        return Collections.unmodifiableSet(copy);
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName);
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}
