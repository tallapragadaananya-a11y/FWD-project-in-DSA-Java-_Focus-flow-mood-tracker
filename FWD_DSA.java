import java.util.*;

public class FWD_DSA {

    static class LogEntry {
        String habit;
        int minutes;
        String mood;        // stored as "1", "2", ..., "5"
        String date;        // yyyy-mm-dd string

        LogEntry(String h, int m, String mood, String d) {
            this.habit = h.trim();
            this.minutes = m;
            this.mood = mood;
            this.date = d.trim();
        }

        @Override
        public String toString() {
            return date + " | " + habit + " | " + minutes + " min | Mood: " + mood;
        }

        int moodValue() {
            try {
                return Integer.parseInt(this.mood);
            } catch (NumberFormatException e) {
                return 0;
            }
        }
    }

    // Main storage: fixed-size array
    static LogEntry[] savedLogs = new LogEntry[100];
    static int logCount = 0;

    // Queue for pending entries
    static Queue<LogEntry> pending = new LinkedList<>();

    // Stack for undo
    static Deque<LogEntry> undoStack = new ArrayDeque<>();

    // Comparator for sorting by date
    static Comparator<LogEntry> dateComparator = (a, b) -> a.date.compareTo(b.date);

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("Focus & Mood Tracker – DSA Features Demo\n");

        while (true) {
            printMenu();
            int choice = getInt(0, 9);

            if (choice == 0) {
                System.out.println("\nGoodbye! Keep tracking your progress!");
                break;
            }

            switch (choice) {
                case 1 -> addToPending();
                case 2 -> showPending();           // ← new: preview queue
                case 3 -> savePending();           // now keeps sorted
                case 4 -> undoLast();
                case 5 -> showSaved();
                case 6 -> bubbleSortByMood();
                case 7 -> findByDateLinear();
                case 8 -> findByDateBinary();      // ← new: binary search
                case 9 -> showFrequencyStats();    // ← new: HashMap stats
                default -> System.out.println("Invalid choice.");
            }
        }
        sc.close();
    }

    static void printMenu() {
        System.out.println("┌─────────────────────────────────────┐");
        System.out.println("│ 1. Add session/mood (to queue)      │");
        System.out.println("│ 2. Show pending queue               │");
        System.out.println("│ 3. Save pending entries             │");
        System.out.println("│ 4. Undo last saved                  │");
        System.out.println("│ 5. Show all saved                   │");
        System.out.println("│ 6. Sort by mood (bubble)            │");
        System.out.println("│ 7. Find by date (linear)            │");
        System.out.println("│ 8. Find by date (binary search)     │");
        System.out.println("│ 9. Show frequency stats (HashMap)   │");
        System.out.println("│ 0. Exit                             │");
        System.out.println("└─────────────────────────────────────┘");
        System.out.print("Choose (0-9): ");
    }

    static int getInt(int min, int max) {
        while (true) {
            System.out.print("→ ");
            try {
                String input = sc.nextLine().trim();
                int v = Integer.parseInt(input);
                if (v >= min && v <= max) {
                    return v;
                }
                System.out.println("Please enter a number between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("That's not a valid number. Try again.");
            }
        }
    }

    static void addToPending() {
        System.out.print("Habit / activity: ");
        String habit = sc.nextLine().trim();

        System.out.print("Minutes (0 for mood only): ");
        int minutes = getInt(0, 300);

        System.out.print("Mood (1-5): ");
        int moodNum = getInt(1, 5);
        String mood = String.valueOf(moodNum);

        System.out.print("Date (yyyy-mm-dd): ");
        String date = sc.nextLine().trim();

        LogEntry entry = new LogEntry(habit, minutes, mood, date);
        pending.offer(entry);
        System.out.println("→ Added to pending queue\n");
    }

    static void showPending() {
        if (pending.isEmpty()) {
            System.out.println("Pending queue is empty.\n");
            return;
        }

        System.out.println("\nPending entries (" + pending.size() + "):");
        int i = 1;
        for (LogEntry e : pending) {
            System.out.printf("  %d) %s%n", i++, e);
        }
        System.out.println("\nUse option 3 to save them.\n");
    }

    static void savePending() {
        int added = 0;
        while (!pending.isEmpty() && logCount < savedLogs.length) {
            LogEntry e = pending.poll();
            savedLogs[logCount++] = e;
            undoStack.push(e);
            added++;
        }

        if (added > 0) {
            // Keep the array sorted by date after save
            Arrays.sort(savedLogs, 0, logCount, dateComparator);
            System.out.println("→ Saved " + added + " entries (total now: " + logCount + ")");
            System.out.println("   (logs are now sorted by date)\n");
        }

        if (!pending.isEmpty()) {
            System.out.println("Warning: storage full – remaining entries still in queue\n");
        }
    }

    static void undoLast() {
        if (undoStack.isEmpty()) {
            System.out.println("Nothing to undo.\n");
            return;
        }

        LogEntry last = undoStack.pop();

        // Remove from array
        for (int i = 0; i < logCount; i++) {
            if (savedLogs[i] == last) {
                for (int j = i; j < logCount - 1; j++) {
                    savedLogs[j] = savedLogs[j + 1];
                }
                savedLogs[--logCount] = null;
                break;
            }
        }

        System.out.println("→ Undid: " + last + "\n");
    }

    static void showSaved() {
        if (logCount == 0) {
            System.out.println("No saved entries yet.\n");
            return;
        }

        System.out.println("\nSaved entries (" + logCount + "):");
        for (int i = 0; i < logCount; i++) {
            System.out.println((i + 1) + ") " + savedLogs[i]);
        }
        System.out.println();
    }

    static void bubbleSortByMood() {
        if (logCount < 2) {
            System.out.println("Nothing to sort.\n");
            return;
        }

        LogEntry[] copy = new LogEntry[logCount];
        System.arraycopy(savedLogs, 0, copy, 0, logCount);

        for (int i = 0; i < logCount - 1; i++) {
            for (int j = 0; j < logCount - i - 1; j++) {
                if (copy[j].moodValue() < copy[j + 1].moodValue()) {
                    LogEntry temp = copy[j];
                    copy[j] = copy[j + 1];
                    copy[j + 1] = temp;
                }
            }
        }

        System.out.println("\nSorted by mood (highest first):");
        for (LogEntry e : copy) {
            System.out.println(e);
        }
        System.out.println();
    }

    static void findByDateLinear() {
        System.out.print("Enter date (yyyy-mm-dd): ");
        String target = sc.nextLine().trim();

        System.out.println("\nEntries on " + target + " (linear search):");
        boolean found = false;
        for (int i = 0; i < logCount; i++) {
            if (savedLogs[i].date.equals(target)) {
                System.out.println(savedLogs[i]);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No entries found.\n");
        } else {
            System.out.println();
        }
    }

    static void findByDateBinary() {
        if (logCount == 0) {
            System.out.println("No saved entries yet.\n");
            return;
        }

        System.out.print("Enter date (yyyy-mm-dd): ");
        String targetDate = sc.nextLine().trim();

        LogEntry dummy = new LogEntry("", 0, "", targetDate);

        int index = Arrays.binarySearch(savedLogs, 0, logCount, dummy, dateComparator);

        if (index < 0) {
            System.out.println("No entries found on " + targetDate + "\n");
            return;
        }

        System.out.println("\nFound entry (binary search):");
        System.out.println(savedLogs[index]);

        // Show nearby entries on same date
        int start = index;
        while (start > 0 && savedLogs[start - 1].date.equals(targetDate)) start--;
        int end = index;
        while (end < logCount - 1 && savedLogs[end + 1].date.equals(targetDate)) end++;

        if (start != end) {
            System.out.println("\nOther entries on the same date:");
            for (int i = start; i <= end; i++) {
                if (i != index) System.out.println("  " + savedLogs[i]);
            }
        }
        System.out.println();
    }

    static void showFrequencyStats() {
        if (logCount == 0) {
            System.out.println("No saved entries yet.\n");
            return;
        }

        Map<String, Integer> habitCount = new HashMap<>();
        Map<String, Integer> moodCount = new HashMap<>();

        for (int i = 0; i < logCount; i++) {
            LogEntry e = savedLogs[i];
            // Habit
            String h = e.habit.trim();
            if (!h.isEmpty()) {
                habitCount.put(h, habitCount.getOrDefault(h, 0) + 1);
            }
            // Mood
            moodCount.put(e.mood, moodCount.getOrDefault(e.mood, 0) + 1);
        }

        // Top habit
        String topHabit = "-";
        int maxHabit = 0;
        for (Map.Entry<String, Integer> entry : habitCount.entrySet()) {
            if (entry.getValue() > maxHabit) {
                maxHabit = entry.getValue();
                topHabit = entry.getKey();
            }
        }

        // Top mood
        String topMood = "-";
        int maxMood = 0;
        for (Map.Entry<String, Integer> entry : moodCount.entrySet()) {
            if (entry.getValue() > maxMood) {
                maxMood = entry.getValue();
                topMood = entry.getKey();
            }
        }

        System.out.println("\nFrequency Statistics:");
        System.out.printf("  Most frequent habit : %s (%d times)%n", topHabit, maxHabit);
        System.out.printf("  Most frequent mood  : %s (%d times)%n", topMood, maxMood);
        System.out.println("  Total entries       : " + logCount);
        System.out.println();
    }
}