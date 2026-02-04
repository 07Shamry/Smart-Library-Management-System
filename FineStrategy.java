public interface FineStrategy {
    double calculateFine(int overdueDays);
}

// --- CONCRETE STRATEGIES ---

class StudentFineStrategy implements FineStrategy {
    @Override
    public double calculateFine(int overdueDays) {
        return overdueDays * 50.0; // LKR 50
    }
}

class FacultyFineStrategy implements FineStrategy {
    @Override
    public double calculateFine(int overdueDays) {
        return overdueDays * 20.0; // LKR 20
    }
}

class GuestFineStrategy implements FineStrategy {
    @Override
    public double calculateFine(int overdueDays) {
        return overdueDays * 100.0; // LKR 100
    }
}