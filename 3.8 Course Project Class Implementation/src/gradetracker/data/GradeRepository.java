package gradetracker.data;

import gradetracker.io.CsvUtil;
import gradetracker.model.Assignment;
import gradetracker.model.Category;
import gradetracker.model.Course;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Loads/saves domain objects from CSV files.
 * Files: data/courses.csv, data/categories.csv, data/grades.csv
 */
public class GradeRepository {
    private final Path root;

    private final Map<String, Course> courses = new LinkedHashMap<>();
    private final List<Category> categories = new ArrayList<>();
    private final List<Assignment> assignments = new ArrayList<>();

    public GradeRepository(Path root) { this.root = root; }

    public void load() throws IOException {
        courses.clear(); categories.clear(); assignments.clear();

        for (String[] r : CsvUtil.readAll(root.resolve("courses.csv"))) {
            if (r.length < 2) continue;
            Course c = new Course(r[0], r[1]);
            for (int i = 2; i + 1 < r.length; i += 2) {
                try { c.getGradingScale().put(Double.parseDouble(r[i]), r[i + 1]); } catch (Exception ignored) {}
            }
            courses.put(c.getId(), c);
        }
        for (String[] r : CsvUtil.readAll(root.resolve("categories.csv"))) {
            if (r.length < 3) continue;
            categories.add(new Category(r[0], r[1], Double.parseDouble(r[2])));
        }
        for (String[] r : CsvUtil.readAll(root.resolve("grades.csv"))) {
            if (r.length < 5) continue;
            String courseId = r[0];
            String category = r[1];
            String name = r[2];
            double possible = Double.parseDouble(r[3]);
            Double earned = r[4].isBlank() ? null : Double.parseDouble(r[4]);
            assignments.add(new Assignment(courseId, category, name, possible, earned));
        }
    }

    public void save() throws IOException {
        CsvUtil.writeAll(root.resolve("courses.csv"),
                courses.values().stream().map(c -> {
                    List<String> row = new ArrayList<>();
                    row.add(c.getId()); row.add(c.getName());
                    c.getGradingScale().forEach((k, v) -> { row.add(Double.toString(k)); row.add(v); });
                    return row.toArray(String[]::new);
                }).collect(Collectors.toList()));

        CsvUtil.writeAll(root.resolve("categories.csv"),
                categories.stream()
                        .map(c -> new String[]{c.getCourseId(), c.getName(), Double.toString(c.getWeight())})
                        .collect(Collectors.toList()));

        CsvUtil.writeAll(root.resolve("grades.csv"),
                assignments.stream()
                        .map(a -> new String[]{
                                a.getCourseId(), a.getCategoryName(), a.getName(),
                                Double.toString(a.getPointsPossible()),
                                a.getPointsEarned() == null ? "" : Double.toString(a.getPointsEarned())
                        }).collect(Collectors.toList()));
    }

    public Collection<Course> getCourses() { return courses.values(); }
    public Course getCourse(String id) { return courses.get(id); }
    public void addCourse(Course c) { courses.put(c.getId(), c); }

    public List<Category> getCategories(String courseId) {
        return categories.stream().filter(c -> c.getCourseId().equals(courseId)).collect(Collectors.toList());
    }
    public void addCategory(Category c) { categories.add(c); }

    public List<Assignment> getAssignments(String courseId) {
        return assignments.stream().filter(a -> a.getCourseId().equals(courseId)).collect(Collectors.toList());
    }
    public List<Assignment> getAssignments(String courseId, String categoryName) {
        return assignments.stream().filter(a ->
                a.getCourseId().equals(courseId) && a.getCategoryName().equalsIgnoreCase(categoryName)).collect(Collectors.toList());
    }
    public void addAssignment(Assignment a) { assignments.add(a); }

    public double weightSum(String courseId) {
        return getCategories(courseId).stream().mapToDouble(Category::getWeight).sum();
    }
}
