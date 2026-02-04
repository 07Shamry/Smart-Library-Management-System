public class LibraryClock {
    private static int currentDay = 1;

    public static void advanceTime(int days) {
        if (days > 0) {
            currentDay += days;
            System.out.println(">> Time Jump: Fast-forwarded " + days + " days. Current Day: " + currentDay);
        } else {
            System.out.println(">> Error: Cannot go back in time or skip 0 days.");
        }
    }

    public static int getCurrentDay() {
        return currentDay;
    }

    // Helper to format dates for display
    public static String getFormattedDate(int day) {
        return "Day " + day;
    }
}