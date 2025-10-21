package gradetracker.model;

import java.util.Objects;

/**
 * Category inside a course (e.g., "Exams", "Homework") with weight [0..1].
 */
public class Category {
    private final String courseId;
    private final String name;
    private final double weight; 

    public Category(String courseId, String name, double weight) {
        if (courseId == null || courseId.isBlank()) throw new IllegalArgumentException("courseId required.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Category name required.");
        if (weight < 0.0 || weight > 1.0) throw new IllegalArgumentException("Weight must be in [0,1].");
        this.courseId = courseId.trim();
        this.name = name.trim();
        this.weight = weight;
    }

    public String getCourseId() { return courseId; }
    public String getName() { return name; }
    public double getWeight() { return weight; }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Category)) return false;
        Category c = (Category) o;
        return courseId.equals(c.courseId) && name.equalsIgnoreCase(c.name);
    }

    @Override public int hashCode() { return Objects.hash(courseId, name.toLowerCase()); }

    @Override public String toString() {
        return "Category{courseId='" + courseId + "', name='" + name + "', weight=" + weight + "}";
    }
}
