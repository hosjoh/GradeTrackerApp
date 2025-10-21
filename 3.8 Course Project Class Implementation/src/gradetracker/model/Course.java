package gradetracker.model;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Represents a single course.
 * ID ties together categories and assignments across CSV files.
 * Optionally carries a letter-grade scale (percent -> letter) for display only.
 */
public class Course {
    private final String id;
    private String name;

    private final Map<Double, String> gradingScale = new LinkedHashMap<>();

    public Course(String id, String name) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Course id required.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Course name required.");
        this.id = id.trim();
        this.name = name.trim();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name required.");
        this.name = name.trim();
    }

    public Map<Double, String> getGradingScale() { return gradingScale; }

    public String letterFor(double percent) {
        if (gradingScale.isEmpty()) return null;
        for (Map.Entry<Double, String> e : gradingScale.entrySet()) {
            if (percent >= e.getKey()) return e.getValue();
        }
        return null;
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        Course course = (Course) o;
        return id.equals(course.id);
    }

    @Override public int hashCode() { return Objects.hash(id); }

    @Override public String toString() {
        return "Course{id='" + id + "', name='" + name + "'}";
    }
}
