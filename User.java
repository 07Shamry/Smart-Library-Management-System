public abstract class User {
    protected String userId;
    protected String name;
    protected String email;
    protected String contactNumber;
    protected String password; // Simple password for login simulation

    public User(String userId, String name, String email, String contactNumber, String password) {
        if (!ValidationUtils.isValidEmail(email)) throw new IllegalArgumentException("Invalid Email");
        if (!ValidationUtils.isValidContact(contactNumber)) throw new IllegalArgumentException("Invalid Contact");

        this.userId = userId;
        this.name = name;
        this.email = email;
        this.contactNumber = contactNumber;
        this.password = password;
    }

    public String getName() { return name; }
    public String getUserId() { return userId; }
    public boolean validatePassword(String inputPass) { return this.password.equals(inputPass); }

    // Abstract method to identify role
    public abstract void displayDashboard();
}
