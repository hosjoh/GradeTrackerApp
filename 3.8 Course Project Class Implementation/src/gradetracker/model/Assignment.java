package gradetracker.model;

import java.util.Objects;

/**
 * Assignment/graded item. If pointsEarned is null, it's a planned/future item.
 */
public class Assignment {
    private final String courseId;
    private final String categoryName;
    private final String name;
    private final double pointsPossible;
    private Double pointsEarned; 

    public Assignment(String courseId, String categoryName, String name, double pointsPossible, Double pointsEarned) {
        if (courseId == null || courseId.isBlank()) throw new IllegalArgumentException("courseId required.");
        if (categoryName == null || categoryName.isBlank()) throw new IllegalArgumentException("category required.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("assignment name required.");
        if (pointsPossible <= 0) throw new IllegalArgumentException("pointsPossible must be > 0.");
        if (pointsEarned != null && (pointsEarned < 0 || pointsEarned > pointsPossible))
            throw new IllegalArgumentException("pointsEarned must be in [0, pointsPossible].");

        this.courseId = courseId.trim();
        this.categoryName = categoryName.trim();
        this.name = name.trim();
        this.pointsPossible = pointsPossible;
        this.pointsEarned = pointsEarned;
    }

    public String getCourseId() { return courseId; }
    public String getCategoryName() { return categoryName; }
    public String getName() { return name; }
    public double getPointsPossible() { return pointsPossible; }
    public Double getPointsEarned() { return pointsEarned; }
    public void setPointsEarned(Double pointsEarned) {
        if (pointsEarned != null && (pointsEarned < 0 || pointsEarned > pointsPossible))
            throw new IllegalArgumentException("pointsEarned must be in [0, pointsPossible].");
        this.pointsEarned = pointsEarned;
    }

    public boolean isGraded() { return pointsEarned != null; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Assignment)) return false;
        Assignment a = (Assignment) o;
        return courseId.equals(a.courseId)
                && categoryName.equalsIgnoreCase(a.categoryName)
                && name.equalsIgnoreCase(a.name);
    }

    @Override public int hashCode() {
        return Objects.hash(courseId, categoryName.toLowerCase(), name.toLowerCase());
    }

    @Override public String toString() {
        return String.format("Assignment{%s | %s | %s : %.2f / %s}",
                courseId, categoryName, name, pointsEarned == null ? 0.0 : pointsEarned, pointsPossible);
    }
}
