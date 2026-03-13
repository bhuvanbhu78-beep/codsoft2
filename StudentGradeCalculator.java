import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Student Grade Calculator
 * Calculates grades, GPA, and provides detailed performance reports.
 */
public class StudentGradeCalculator {

    // ── Grade thresholds ──────────────────────────────────────────────────────

    static final Map<String, double[]> GRADE_SCALE = new HashMap<>();
    static {
        GRADE_SCALE.put("A+", new double[]{97, 100});
        GRADE_SCALE.put("A",  new double[]{93, 96.99});
        GRADE_SCALE.put("A-", new double[]{90, 92.99});
        GRADE_SCALE.put("B+", new double[]{87, 89.99});
        GRADE_SCALE.put("B",  new double[]{83, 86.99});
        GRADE_SCALE.put("B-", new double[]{80, 82.99});
        GRADE_SCALE.put("C+", new double[]{77, 79.99});
        GRADE_SCALE.put("C",  new double[]{73, 76.99});
        GRADE_SCALE.put("C-", new double[]{70, 72.99});
        GRADE_SCALE.put("D+", new double[]{67, 69.99});
        GRADE_SCALE.put("D",  new double[]{63, 66.99});
        GRADE_SCALE.put("D-", new double[]{60, 62.99});
        GRADE_SCALE.put("F",  new double[]{0,  59.99});
    }

    // ── Inner classes ─────────────────────────────────────────────────────────

    static class Subject {
        String name;
        double score;       // 0–100
        double creditHours;

        Subject(String name, double score, double creditHours) {
            if (score < 0 || score > 100)
                throw new IllegalArgumentException("Score must be 0–100 for subject: " + name);
            if (creditHours <= 0)
                throw new IllegalArgumentException("Credit hours must be positive for subject: " + name);
            this.name        = name;
            this.score       = score;
            this.creditHours = creditHours;
        }

        /** Letter grade derived from score. */
        String getLetterGrade() {
            if (score >= 97) return "A+";
            if (score >= 93) return "A";
            if (score >= 90) return "A-";
            if (score >= 87) return "B+";
            if (score >= 83) return "B";
            if (score >= 80) return "B-";
            if (score >= 77) return "C+";
            if (score >= 73) return "C";
            if (score >= 70) return "C-";
            if (score >= 67) return "D+";
            if (score >= 63) return "D";
            if (score >= 60) return "D-";
            return "F";
        }

        /** Grade points on a 4.0 scale. */
        double getGradePoints() {
            if (score >= 97) return 4.0;
            if (score >= 93) return 4.0;
            if (score >= 90) return 3.7;
            if (score >= 87) return 3.3;
            if (score >= 83) return 3.0;
            if (score >= 80) return 2.7;
            if (score >= 77) return 2.3;
            if (score >= 73) return 2.0;
            if (score >= 70) return 1.7;
            if (score >= 67) return 1.3;
            if (score >= 63) return 1.0;
            if (score >= 60) return 0.7;
            return 0.0;
        }

        boolean isPassing() { return score >= 60; }
    }

    static class Student {
        String name;
        String id;
        List<Subject> subjects = new ArrayList<>();

        Student(String name, String id) {
            this.name = name;
            this.id   = id;
        }

        void addSubject(Subject s) { subjects.add(s); }

        /** Simple average of all subject scores. */
        double getAverageScore() {
            if (subjects.isEmpty()) return 0;
            double total = 0;
            for (Subject s : subjects) total += s.score;
            return total / subjects.size();
        }

        /** Weighted GPA using credit hours. */
        double getGPA() {
            if (subjects.isEmpty()) return 0;
            double weightedPoints = 0;
            double totalCredits   = 0;
            for (Subject s : subjects) {
                weightedPoints += s.getGradePoints() * s.creditHours;
                totalCredits   += s.creditHours;
            }
            return totalCredits == 0 ? 0 : weightedPoints / totalCredits;
        }

        double getTotalCredits() {
            double total = 0;
            for (Subject s : subjects) total += s.creditHours;
            return total;
        }

        int getFailingCount() {
            int count = 0;
            for (Subject s : subjects) if (!s.isPassing()) count++;
            return count;
        }

        Subject getHighestScoringSubject() {
            Subject best = null;
            for (Subject s : subjects)
                if (best == null || s.score > best.score) best = s;
            return best;
        }

        Subject getLowestScoringSubject() {
            Subject worst = null;
            for (Subject s : subjects)
                if (worst == null || s.score < worst.score) worst = s;
            return worst;
        }

        String getOverallGrade() {
            double avg = getAverageScore();
            if (avg >= 97) return "A+";
            if (avg >= 93) return "A";
            if (avg >= 90) return "A-";
            if (avg >= 87) return "B+";
            if (avg >= 83) return "B";
            if (avg >= 80) return "B-";
            if (avg >= 77) return "C+";
            if (avg >= 73) return "C";
            if (avg >= 70) return "C-";
            if (avg >= 67) return "D+";
            if (avg >= 63) return "D";
            if (avg >= 60) return "D-";
            return "F";
        }

        String getPerformanceRemark() {
            double avg = getAverageScore();
            if (avg >= 90) return "Outstanding";
            if (avg >= 80) return "Excellent";
            if (avg >= 70) return "Good";
            if (avg >= 60) return "Satisfactory";
            if (avg >= 50) return "Needs Improvement";
            return "Failing — Immediate Action Required";
        }
    }

    // ── Report printer ────────────────────────────────────────────────────────

    static void printReport(Student student) {
        String line  = "=".repeat(60);
        String dline = "-".repeat(60);

        System.out.println("\n" + line);
        System.out.println("         STUDENT GRADE REPORT");
        System.out.println(line);
        System.out.printf("  Name   : %s%n", student.name);
        System.out.printf("  ID     : %s%n", student.id);
        System.out.println(dline);

        // Subject table header
        System.out.printf("  %-20s %6s %7s %6s %8s%n",
                "Subject", "Credits", "Score", "Grade", "Points");
        System.out.println(dline);

        for (Subject s : student.subjects) {
            System.out.printf("  %-20s %6.1f %7.2f %6s %8.1f%s%n",
                    s.name,
                    s.creditHours,
                    s.score,
                    s.getLetterGrade(),
                    s.getGradePoints(),
                    s.isPassing() ? "" : "  [FAIL]");
        }

        System.out.println(dline);

        // Summary
        Subject best  = student.getHighestScoringSubject();
        Subject worst = student.getLowestScoringSubject();

        System.out.printf("  Average Score   : %.2f%%%n",    student.getAverageScore());
        System.out.printf("  Overall Grade   : %s%n",        student.getOverallGrade());
        System.out.printf("  GPA (4.0 scale) : %.2f%n",      student.getGPA());
        System.out.printf("  Total Credits   : %.1f%n",      student.getTotalCredits());
        System.out.printf("  Subjects Passed : %d / %d%n",
                student.subjects.size() - student.getFailingCount(),
                student.subjects.size());

        if (best  != null) System.out.printf("  Best Subject    : %s (%.1f)%n", best.name,  best.score);
        if (worst != null) System.out.printf("  Weakest Subject : %s (%.1f)%n", worst.name, worst.score);

        System.out.printf("  Remark          : %s%n", student.getPerformanceRemark());
        System.out.println(line + "\n");
    }

    // ── Interactive mode ──────────────────────────────────────────────────────

    static Student collectFromConsole(Scanner sc) {
        System.out.print("Enter student name : ");
        String name = sc.nextLine().trim();
        System.out.print("Enter student ID   : ");
        String id = sc.nextLine().trim();

        Student student = new Student(name, id);

        System.out.print("Number of subjects : ");
        int count = Integer.parseInt(sc.nextLine().trim());

        for (int i = 1; i <= count; i++) {
            System.out.printf("\n  -- Subject %d --%n", i);
            System.out.print("  Name         : ");
            String sName = sc.nextLine().trim();
            System.out.print("  Score (0-100): ");
            double score = Double.parseDouble(sc.nextLine().trim());
            System.out.print("  Credit Hours : ");
            double credits = Double.parseDouble(sc.nextLine().trim());
            student.addSubject(new Subject(sName, score, credits));
        }
        return student;
    }

    // ── Main ──────────────────────────────────────────────────────────────────

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║   Student Grade Calculator  v1.0     ║");
        System.out.println("╚══════════════════════════════════════╝");
        System.out.println("\nChoose mode:");
        System.out.println("  1 - Interactive (enter data manually)");
        System.out.println("  2 - Demo       (pre-loaded sample data)");
        System.out.print("Your choice: ");

        Scanner sc = new Scanner(System.in);
        String choice = sc.nextLine().trim();

        Student student;

        if ("1".equals(choice)) {
            student = collectFromConsole(sc);
        } else {
            // ── Demo data ─────────────────────────────────────────────────────
            student = new Student("Alice Johnson", "STU-2024-001");
            student.addSubject(new Subject("Mathematics",        92.5, 4));
            student.addSubject(new Subject("Physics",            85.0, 3));
            student.addSubject(new Subject("Computer Science",   96.0, 4));
            student.addSubject(new Subject("English Literature", 78.5, 3));
            student.addSubject(new Subject("Chemistry",          55.0, 3)); // failing
            student.addSubject(new Subject("History",            88.0, 2));
        }

        printReport(student);
        sc.close();
    }
}