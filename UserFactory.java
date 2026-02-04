public class UserFactory {
    public static Member createMember(String type, String id, String name, String email, String contact, String password) {
        if (!ValidationUtils.isValidMembershipType(type)) {
            throw new IllegalArgumentException("Invalid membership type.");
        }
        // This is where we create the specific member with specific rules
        return new Member(id, name, email, contact, password, type);
    }
}