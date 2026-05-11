import java.util.Arrays;
import java.util.Scanner;

/**
 * Student Grades Management System — VERSION 2.1
 * Updated with a "Calculate another class" feature.
 */
public class StudentGradesV2 {

    static final String DIVIDER  = "=".repeat(55);
    static final String THIN_DIV = "-".repeat(55);

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean keepRunning = true;

        do {
            printBanner();

            // ── 1. Get number of students from user ─────────────────
            System.out.print("How many students will you enter? (2-50): ");
            int n = readInt(scanner, 2, 50);

            // ── 2. Declare arrays dynamically ───────────────────────
            String[] names  = new String[n];
            int[]    scores = new int[n];

            // ── 3. Input names and scores in a loop ─────────────────
            System.out.println();
            for (int i = 0; i < n; i++) {
                System.out.print("  Student " + (i + 1) + " name        : ");
                names[i] = readName(scanner);

                System.out.print("  Student " + (i + 1) + " score (0-100): ");
                scores[i] = readInt(scanner, 0, 100);
                System.out.println();
            }

            // ── 4. Display original roster ──────────────────────────
            displayRoster(names, scores);

            // ── 5. Class statistics ─────────────────────────────────
            double average = calculateAverage(scores);
            int    highIdx = findHighestIndex(scores);
            int    lowIdx  = findLowestIndex(scores);

            System.out.println("\n" + DIVIDER);
            System.out.println("  CLASS STATISTICS");
            System.out.println(DIVIDER);
            System.out.printf("  Class average  : %.2f%n", average);
            System.out.printf("  Highest score  : %d  (%s)%n", scores[highIdx], names[highIdx]);
            System.out.printf("  Lowest  score  : %d  (%s)%n", scores[lowIdx],  names[lowIdx]);

            // ── 6. Sorted ranking ───────────────────────────────────
            displaySortedRoster(names, scores);

            // ── 7. Grade distribution ───────────────────────────────
            displayGradeDistribution(scores);

            // ── 8. Search / Restart / Quit Loop ─────────────────────
            // This now controls if the main loop runs again
            keepRunning = searchAndRestartMenu(names, scores, scanner);

        } while (keepRunning);

        System.out.println("\n  Finalizing system... Goodbye!");
        scanner.close();
    }

    /**
     * Modified Search Loop to handle the "Restart" or "Quit" logic.
     * Returns true if the user wants to calculate another class.
     * Returns false if the user wants to quit.
     */
    static boolean searchAndRestartMenu(String[] names, int[] scores, Scanner scanner) {
        System.out.println("\n  STUDENT SEARCH & OPTIONS");
        System.out.println(THIN_DIV);

        while (true) {
            System.out.println("  1. Enter student name to search");
            System.out.println("  2. Calculate another class");
            System.out.print("  (or type 'quit' to exit): ");
            
            String choice = scanner.nextLine().trim();

            if (choice.equalsIgnoreCase("quit")) {
                return false; // Stop the program
            }

            if (choice.equals("2")) {
                System.out.println("\n--- Resetting for New Class ---\n");
                return true; // Restart the main loop
            }

            // If they chose 1 or just typed a name
            String query = choice.equals("1") ? "" : choice;
            if (query.isEmpty()) {
                System.out.print("  Enter name to search: ");
                query = scanner.nextLine().trim();
            }

            int idx = linearSearch(names, query);
            if (idx != -1) {
                System.out.printf("  FOUND  >> %-20s | Score: %-4d | Grade: %s%n%n",
                        names[idx], scores[idx], letterGrade(scores[idx]));
            } else {
                System.out.println("  NOT FOUND >> \"" + query + "\" — try again or select an option.\n");
            }
        }
    }

    // ───────────────────────────────────────────────────────────
    //  ALGORITHMS & HELPERS (Keep existing logic)
    // ───────────────────────────────────────────────────────────

    static void displayRoster(String[] names, int[] scores) {
        System.out.println("\n" + DIVIDER);
        System.out.printf("  %-5s %-20s %-8s %-6s%n", "No.", "Name", "Score", "Grade");
        System.out.println(THIN_DIV);
        for (int i = 0; i < names.length; i++) {
            System.out.printf("  %-5d %-20s %-8d %-6s%n", (i + 1), names[i], scores[i], letterGrade(scores[i]));
        }
        System.out.println(DIVIDER);
    }

    static void displaySortedRoster(String[] names, int[] scores) {
        int n = names.length;
        String[] sortedNames = Arrays.copyOf(names, n);
        int[] sortedScores = Arrays.copyOf(scores, n);
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - 1 - i; j++) {
                if (sortedScores[j] < sortedScores[j + 1]) {
                    int tmpS = sortedScores[j]; sortedScores[j] = sortedScores[j+1]; sortedScores[j+1] = tmpS;
                    String tmpN = sortedNames[j]; sortedNames[j] = sortedNames[j+1]; sortedNames[j+1] = tmpN;
                }
            }
        }
        System.out.println("\n" + DIVIDER + "\n  SORTED RANKING\n" + THIN_DIV);
        for (int i = 0; i < sortedNames.length; i++) {
            System.out.printf("  %-5d %-20s %-8d %-6s%n", (i+1), sortedNames[i], sortedScores[i], letterGrade(sortedScores[i]));
        }
    }

    static void displayGradeDistribution(int[] scores) {
        int[] counts = new int[5];
        for (int s : scores) {
            if (s >= 90) counts[0]++; else if (s >= 80) counts[1]++;
            else if (s >= 70) counts[2]++; else if (s >= 60) counts[3]++; else counts[4]++;
        }
        String[] labels = {"A (90-100)", "B (80-89)", "C (70-79)", "D (60-69)", "F (below 60)"};
        System.out.println("\n" + DIVIDER + "\n  GRADE DISTRIBUTION\n" + THIN_DIV);
        for (int i = 0; i < labels.length; i++) {
            System.out.printf("  %-14s : %s %d%n", labels[i], "*".repeat(counts[i] * 3), counts[i]);
        }
    }

    static double calculateAverage(int[] scores) {
        int sum = 0;
        for (int s : scores) sum += s;
        return (double) sum / scores.length;
    }

    static int findHighestIndex(int[] scores) {
        int max = 0;
        for (int i = 1; i < scores.length; i++) if (scores[i] > scores[max]) max = i;
        return max;
    }

    static int findLowestIndex(int[] scores) {
        int min = 0;
        for (int i = 1; i < scores.length; i++) if (scores[i] < scores[min]) min = i;
        return min;
    }

    static int linearSearch(String[] names, String query) {
        for (int i = 0; i < names.length; i++) if (names[i].equalsIgnoreCase(query)) return i;
        return -1;
    }

    static String letterGrade(int score) {
        if (score >= 90) return "A"; if (score >= 80) return "B";
        if (score >= 70) return "C"; if (score >= 60) return "D"; return "F";
    }

    static int readInt(Scanner scanner, int min, int max) {
        while (true) {
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val >= min && val <= max) return val;
                System.out.print("  Out of range (" + min + "-" + max + "): ");
            } catch (Exception e) { System.out.print("  Invalid number: "); }
        }
    }

    static String readName(Scanner scanner) {
        while (true) {
            String name = scanner.nextLine().trim();
            if (!name.isEmpty() && name.matches("[a-zA-Z ]+")) return name;
            System.out.print("  Invalid name: ");
        }
    }

    static void printBanner() {
        System.out.println("\n" + DIVIDER + "\n   STUDENT GRADES MANAGEMENT SYSTEM — V2.1\n" + DIVIDER);
    }
}