package freshmart.model;

// Delivery time slots the customer can choose from (assumption: three fixed slots).
public enum TimeSlot {
    MORNING("08:00 - 12:00"),
    AFTERNOON("12:00 - 16:00"),
    EVENING("16:00 - 20:00");

    private final String label;

    TimeSlot(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
