package gradetracker.app;

import gradetracker.data.GradeRepository;
import gradetracker.model.Assignment;
import gradetracker.model.Category;
import gradetracker.model.Course;
import gradetracker.service.GradeCalculator;

import java.nio.file.Paths;
import java.util.Locale;
import java.util.Scanner;

/**
 * Console UI for adding courses/categories/assignments, viewing summaries,
 * and running a simple "what-if" calculation.
 */
public class GradeTrackerApp {
    private final GradeRepository repo;
    private final GradeCalculator calc;
    private final Scanner in = new Scanner(System.in);

    public GradeTrackerApp() {
        this.repo = new GradeRepository(Paths.get("data"));
        this.calc = new GradeCalculator(repo);
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.US);
        GradeTrackerApp app = new GradeTrackerApp();
        app.run();
    }

    private void run() throws Exception {
        repo.load();
        System.out.println("=== Course Grade Tracker ===");
        boolean loop = true;
        while (loop) {
            System.out.println("\nMenu:");
            System.out.println(" 1) List courses");
            System.out.println(" 2) Add course");
            System.out.println(" 3) Add category to course");
            System.out.println(" 4) Add assignment");
            System.out.println(" 5) Enter/Update assignment score");
            System.out.println(" 6) Show course dashboard");
            System.out.println(" 7) What-if: required points for next assignment");
            System.out.println(" 8) Save");
            System.out.println(" 9) Save & Exit");
            System.out.print("Choice: ");
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> listCourses();
                    case "2" -> addCourse();
                    case "3" -> addCategory();
                    case "4" -> addAssignment(false);
                    case "5" -> addAssignment(true);
                    case "6" -> showCourse();
                    case "7" -> whatIf();
                    case "8" -> { repo.save(); System.out.println("Saved."); }
                    case "9" -> { repo.save(); System.out.println("Saved. Goodbye!"); loop = false; }
                    default -> System.out.println("Unknown choice.");
                }
            } catch (Exception ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private void listCourses() {
        if (repo.getCourses().isEmpty()) {
            System.out.println("No courses yet.");
            return;
        }
        repo.getCourses().forEach(c -> System.out.printf("- %s (%s)%n", c.getName(), c.getId()));
        System.out.printf("(%d total)%n", repo.getCourses().size());
    }

    private void addCourse() {
        System.out.print("Course ID (unique, short): ");
        String id = in.nextLine().trim();
        System.out.print("Course name: ");
        String name = in.nextLine().trim();
        Course c = new Course(id, name);
        c.getGradingScale().put(90.0, "A");
        c.getGradingScale().put(80.0, "B");
        c.getGradingScale().put(70.0, "C");
        c.getGradingScale().put(60.0, "D");
        repo.addCourse(c);
        System.out.println("Added " + c);
    }

    private void addCategory() {
        System.out.print("Course ID: ");
        String courseId = in.nextLine().trim();
        ensureCourse(courseId);
        System.out.print("Category name: ");
        String name = in.nextLine().trim();
        System.out.print("Weight (as percent, e.g., 25 for 25%): ");
        double weight = Double.parseDouble(in.nextLine().trim()) / 100.0;
        repo.addCategory(new Category(courseId, name, weight));
        double sum = repo.weightSum(courseId);
        System.out.printf(Locale.US, "Added. Current weight sum for %s = %.0f%%%n",
                courseId, sum * 100.0);
        if (sum > 1.001) System.out.println("WARNING: weights exceed 100%.");
    }

    private void addAssignment(boolean updateScoreOnly) {
        System.out.print("Course ID: ");
        String courseId = in.nextLine().trim();
        ensureCourse(courseId);
        System.out.print("Category name: ");
        String cat = in.nextLine().trim();
        System.out.print("Assignment name: ");
        String name = in.nextLine().trim();
        System.out.print("Points possible: ");
        double possible = Double.parseDouble(in.nextLine().trim());

        Double earned = null;
        if (updateScoreOnly) {
            System.out.print("Points earned (blank for planned/not graded): ");
            String s = in.nextLine().trim();
            earned = s.isBlank() ? null : Double.parseDouble(s);
        }
        Assignment a = new Assignment(courseId, cat, name, possible, earned);
        repo.addAssignment(a);
        System.out.println("Recorded: " + a);
    }

    private void showCourse() {
        System.out.print("Course ID: ");
        String id = in.nextLine().trim();
        Course c = ensureCourse(id);
        System.out.println(calc.courseSummary(c));
    }

    private void whatIf() {
        System.out.print("Course ID: ");
        String id = in.nextLine().trim();
        ensureCourse(id);
        System.out.print("Category name: ");
        String cat = in.nextLine().trim();
        System.out.print("Next assignment points possible: ");
        double pts = Double.parseDouble(in.nextLine().trim());
        System.out.print("Target overall percent (e.g., 89.5): ");
        double tgt = Double.parseDouble(in.nextLine().trim());

        double needed = calc.requiredPointsForNextAssignment(id, cat, pts, tgt);
        if (Double.isNaN(needed)) {
            System.out.println("Target is not achievable on this single next assignment (or invalid input).");
        } else {
            System.out.printf(Locale.US,
                    "You need %.2f / %.2f on the next %s assignment to reach %.2f%%%n",
                    needed, pts, cat, tgt);
        }
    }

    private Course ensureCourse(String id) {
        Course c = repo.getCourse(id);
        if (c == null) throw new IllegalArgumentException("No course found with id: " + id);
        return c;
    }
}
