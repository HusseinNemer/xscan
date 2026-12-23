package raven.forms;

public class Appointment {
    private final String name;
    private final String email;
    private final String date;
    private final String time;
    private final String notes;

    public Appointment(String name, String email, String date, String time, String notes) {
        this.name = name;
        this.email = email;
        this.date = date;
        this.time = time;
        this.notes = notes;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

}
