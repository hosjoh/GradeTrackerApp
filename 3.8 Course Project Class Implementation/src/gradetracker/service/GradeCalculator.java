package gradetracker.service;

import gradetracker.data.GradeRepository;
import gradetracker.model.Assignment;
import gradetracker.model.Category;
import gradetracker.model.Course;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Locale;

public class GradeCalculator {
    private final GradeRepository repo;

    public GradeCalculator(GradeRepository repo) { this.repo = repo; }

    public double overallPercent(String courseId) {
        double total = 0.0;
        for (Category cat : repo.getCategories(courseId)) {
            double catAvg = categoryPercent(courseId, cat.getName());
            if (!Double.isNaN(catAvg)) total += catAvg * cat.getWeight();
        }
        return total * 100.0; 
    }

    public double categoryPercent(String courseId, String categoryName) {
        List<Assignment> as = repo.getAssignments(courseId, categoryName).stream().filter(Assignment::isGraded).toList();
        if (as.isEmpty()) return Double.NaN;
        double earned = as.stream().mapToDouble(a -> a.getPointsEarned()).sum();
        double possible = as.stream().mapToDouble(Assignment::getPointsPossible).sum();
        if (possible == 0) return Double.NaN;
        return earned / possible;
    }


    public double requiredPointsForNextAssignment(String courseId, String categoryName,
                                                  double nextPointsPossible, double targetOverallPercent) {
        double target = targetOverallPercent / 100.0;
        double currentWeighted = 0.0;

        Category category = repo.getCategories(courseId).stream()
                .filter(c -> c.getName().equalsIgnoreCase(categoryName)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + categoryName));

        for (Category cat : repo.getCategories(courseId)) {
            if (!cat.getName().equalsIgnoreCase(categoryName)) {
                double p = categoryPercent(courseId, cat.getName());
                if (!Double.isNaN(p)) currentWeighted += p * cat.getWeight();
            }
        }

        List<Assignment> graded = repo.getAssignments(courseId, categoryName).stream().filter(Assignment::isGraded).toList();
        double earned = graded.stream().mapToDouble(a -> a.getPointsEarned()).sum();
        double possible = graded.stream().mapToDouble(Assignment::getPointsPossible).sum();

        double w = category.getWeight();
        double neededCatFraction = (target - currentWeighted) / w;
        double numeratorNeeded = neededCatFraction * (possible + nextPointsPossible) - earned;
        if (Double.isNaN(neededCatFraction)) return Double.NaN;
        if (nextPointsPossible <= 0) return Double.NaN;

        if (numeratorNeeded < 0) return 0.0;
        if (numeratorNeeded > nextPointsPossible) return Double.NaN;
        return numeratorNeeded;
    }

    public String courseSummary(Course c) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.US, "%s (%s)%n", c.getName(), c.getId()));
        double overall = overallPercent(c.getId());
        String letter = c.letterFor(overall);
        sb.append(String.format(Locale.US, "  Overall: %.2f%%%s%n", overall, letter == null ? "" : " (" + letter + ")"));
        for (Category cat : repo.getCategories(c.getId())) {
            double p = categoryPercent(c.getId(), cat.getName());
            List<Assignment> as = repo.getAssignments(c.getId(), cat.getName());
            DoubleSummaryStatistics graded = as.stream().filter(Assignment::isGraded)
                    .mapToDouble(Assignment::getPointsPossible).summaryStatistics();
            long planned = as.stream().filter(a -> !a.isGraded()).count();
            sb.append(String.format(Locale.US, "  - %-14s weight=%4.0f%%  avg=%s  graded=%d items  planned=%d%n",
                    cat.getName(), cat.getWeight() * 100.0,
                    Double.isNaN(p) ? "N/A" : String.format(Locale.US, "%.2f%%", p * 100.0),
                    graded.getCount(), planned));
        }
        return sb.toString();
    }
}
