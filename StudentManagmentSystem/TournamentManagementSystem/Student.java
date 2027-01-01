import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Student {
    private final String id;
    private final String name;
    private final String batch;
    private final String course;
    private final String level;
    private final ArrayList<TournamentEnrollment> enrollments = new ArrayList<>();

    public Student(String id, String name, String batch, String course, String level) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.batch = requireText(batch, "batch");
        this.course = requireText(course, "course");
        this.level = requireText(level, "level");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBatch() {
        return batch;
    }

    public String getCourse() {
        return course;
    }

    public String getLevel() {
        return level;
    }

    public List<TournamentEnrollment> getEnrollments() {
        return Collections.unmodifiableList(new ArrayList<>(enrollments));
    }

    public boolean isEnrolledIn(Tournament tournament) {
        Objects.requireNonNull(tournament, "tournament");
        for (TournamentEnrollment enrollment : enrollments) {
            if (enrollment.getTournament() == tournament) {
                return true;
            }
        }
        return false;
    }

    void addEnrollment(TournamentEnrollment enrollment) {
        Objects.requireNonNull(enrollment, "enrollment");
        if (isEnrolledIn(enrollment.getTournament())) {
            throw new IllegalStateException("Student is already enrolled in this tournament.");
        }
        enrollments.add(enrollment);
    }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName);
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank.");
        }
        return value.trim();
    }
}
