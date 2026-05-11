import java.util.Arrays;
import java.util.Scanner;

/**
 * Student Grades Management System — VERSION 1
 * Uses hardcoded data for 5 students.
 *
 * Features:
 *  - Array declaration and initialization with literals
 *  - Display roster using a for loop
 *  - Calculate class average (for-each loop)
 *  - Find highest and lowest scores
 *  - Display sorted ranking (bubble sort)
 *  - Grade distribution (for-each loop)
 *  - Search student by name (linear search)
 */
public class StudentGradesV1 {

    static final String DIVIDER  = "=".repeat(55);
    static final String THIN_DIV = "-".repeat(55);

    public static void main(String[] args) {
        // ── 1. Array Declaration & Initialization ──────────────
        String[] names  = {"Alice", "Bob", "Charlie", "Diana", "Ethan"};
        int[]    scores = {88,       72,    95,         60,      81};

        Scanner scanner = new Scanner(System.in);

        printBanner();

        // ── 2. Display original roster ──────────────────────────
        displayRoster(names, scores);

        // ── 3. Class statistics ─────────────────────────────────
        double average = calculateAverage(scores);
        int    highIdx = findHighestIndex(scores);
        int    lowIdx  = findLowestIndex(scores);

        System.out.println("\n" + DIVIDER);
        System.out.println("  CLASS STATISTICS");
        System.out.println(DIVIDER);
        System.out.printf("  Class average  : %.2f%n", average);
        System.out.printf("  Highest score  : %d  (%s)%n", scores[highIdx], names[highIdx]);
        System.out.printf("  Lowest  score  : %d  (%s)%n", scores[lowIdx],  names[lowIdx]);

        // ── 4. Sorted ranking ───────────────────────────────────
        displaySortedRoster(names, scores);

        // ── 5. Grade distribution ───────────────────────────────
        displayGradeDistribution(scores);

        // ── 6. Search by name ───────────────────────────────────
        searchLoop(names, scores, scanner);

        scanner.close();
    }

    // ───────────────────────────────────────────────────────────
    //  DISPLAY — ORIGINAL ROSTER
    // ───────────────────────────────────────────────────────────
    static void displayRoster(String[] names, int[] scores) {
        System.out.println("\n" + DIVIDER);
        System.out.printf("  %-5s %-20s %-8s %-6s%n", "No.", "Name", "Score", "Grade");
        System.out.println(THIN_DIV);

        for (int i = 0; i < names.length; i++) {             // for loop (needs index)
            System.out.printf("  %-5d %-20s %-8d %-6s%n",
                    (i + 1), names[i], scores[i], letterGrade(scores[i]));
        }
        System.out.println(DIVIDER);
    }

    // ───────────────────────────────────────────────────────────
    //  DISPLAY — SORTED ROSTER (Descending)
    // ───────────────────────────────────────────────────────────
    static void displaySortedRoster(String[] names, int[] scores) {
        int n = names.length;

        // Copy arrays to avoid modifying the originals
        String[] sortedNames  = Arrays.copyOf(names,  n);
        int[]    sortedScores = Arrays.copyOf(scores, n);

        // Bubble sort — descending order
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                if (sortedScores[j] < sortedScores[j + 1]) {
                    // Swap scores
                    int    tmpScore        = sortedScores[j];
                    sortedScores[j]        = sortedScores[j + 1];
                    sortedScores[j + 1]    = tmpScore;
                    // Swap names (keep parallel arrays in sync)
                    String tmpName         = sortedNames[j];
                    sortedNames[j]         = sortedNames[j + 1];
                    sortedNames[j + 1]     = tmpName;
                }
            }
        }

        System.out.println("\n" + DIVIDER);
        System.out.println("  SORTED RANKING  (Highest to Lowest)");
        System.out.println(THIN_DIV);
        System.out.printf("  %-5s %-20s %-8s %-6s%n", "Rank", "Name", "Score", "Grade");
        System.out.println(THIN_DIV);

        int rank = 1;
        for (int i = 0; i < sortedNames.length; i++) {
            System.out.printf("  %-5d %-20s %-8d %-6s%n",
                    rank++, sortedNames[i], sortedScores[i], letterGrade(sortedScores[i]));
        }
        System.out.println(DIVIDER);
    }

    // ───────────────────────────────────────────────────────────
    //  GRADE DISTRIBUTION
    // ───────────────────────────────────────────────────────────
    static void displayGradeDistribution(int[] scores) {
        int[] counts = new int[5]; // index: 0=A, 1=B, 2=C, 3=D, 4=F

        for (int score : scores) {           // for-each loop
            if      (score >= 90) counts[0]++;
            else if (score >= 80) counts[1]++;
            else if (score >= 70) counts[2]++;
            else if (score >= 60) counts[3]++;
            else                  counts[4]++;
        }

        String[] labels = {"A (90-100)", "B (80-89)", "C (70-79)", "D (60-69)", "F (below 60)"};

        System.out.println("\n" + DIVIDER);
        System.out.println("  GRADE DISTRIBUTION");
        System.out.println(THIN_DIV);

        for (int i = 0; i < labels.length; i++) {
            String bar = "*".repeat(counts[i] * 3);
            System.out.printf("  %-14s : %-20s %d%n", labels[i], bar, counts[i]);
        }
        System.out.println(DIVIDER);
    }

    // ───────────────────────────────────────────────────────────
    //  SEARCH LOOP
    // ───────────────────────────────────────────────────────────
    static void searchLoop(String[] names, int[] scores, Scanner scanner) {
        System.out.println("\n  STUDENT SCORE SEARCH");
        System.out.println(THIN_DIV);

        while (true) {
            System.out.print("  Enter student name (or 'quit' to exit): ");
            String query = scanner.nextLine().trim();

            if (query.equalsIgnoreCase("quit") || query.isEmpty()) {
                System.out.println("\n  Goodbye!");
                break;
            }

            int idx = linearSearch(names, query);
            if (idx != -1) {
                System.out.printf("  FOUND  >> %-20s | Score: %-4d | Grade: %s%n%n",
                        names[idx], scores[idx], letterGrade(scores[idx]));
            } else {
                System.out.println("  NOT FOUND >> \"" + query + "\" — check spelling and try again.\n");
            }
        }
    }

    // ───────────────────────────────────────────────────────────
    //  ALGORITHMS
    // ───────────────────────────────────────────────────────────

    /** Calculates and returns the class average score. */
    static double calculateAverage(int[] scores) {
        int sum = 0;
        for (int score : scores) {   // for-each loop
            sum += score;
        }
        return (double) sum / scores.length;
    }

    /** Returns the array index of the highest score. */
    static int findHighestIndex(int[] scores) {
        int maxIdx = 0;
        for (int i = 1; i < scores.length; i++) {
            if (scores[i] > scores[maxIdx]) maxIdx = i;
        }
        return maxIdx;
    }

    /** Returns the array index of the lowest score. */
    static int findLowestIndex(int[] scores) {
        int minIdx = 0;
        for (int i = 1; i < scores.length; i++) {
            if (scores[i] < scores[minIdx]) minIdx = i;
        }
        return minIdx;
    }

    /**
     * Linear search — case-insensitive name match.
     * Returns the index if found, or -1 if not found.
     */
    static int linearSearch(String[] names, String query) {
        for (int i = 0; i < names.length; i++) {
            if (names[i].equalsIgnoreCase(query)) return i;
        }
        return -1;
    }

    /** Maps a numeric score to a letter grade. */
    static String letterGrade(int score) {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }

    // ───────────────────────────────────────────────────────────
    //  BANNER
    // ───────────────────────────────────────────────────────────
    static void printBanner() {
        System.out.println();
        System.out.println(DIVIDER);
        System.out.println("   STUDENT GRADES MANAGEMENT SYSTEM — V1");
        System.out.println("   Hardcoded Data | Arrays | Loops | Search");
        System.out.println(DIVIDER);
        System.out.println();
    }
}