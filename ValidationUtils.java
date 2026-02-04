import java.util.regex.Pattern;

public class ValidationUtils {

    // Basic Email Regex
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    // Basic Phone (10 digits)
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$");

    public static boolean isValidString(String input) {
        return input != null && !input.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return isValidString(email) && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isValidContact(String contact) {
        return isValidString(contact) && PHONE_PATTERN.matcher(contact).matches();
    }

    public static boolean isPositiveNumber(double number) {
        return number > 0;
    }

    public static boolean isValidMembershipType(String type) {
        if (!isValidString(type)) return false;
        String t = type.toLowerCase();
        return t.equals("student") || t.equals("faculty") || t.equals("guest");
    }
}