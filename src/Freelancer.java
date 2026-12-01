import java.util.ArrayList;

// Freelancer IS-A Person (inheritance).
public class Freelancer extends Person {
    private double hourlyRate;
    private ArrayList<String> skills = new ArrayList<>();

    // Constructor overloading: without skills ...
    public Freelancer(String id, String name, String email, double hourlyRate) {
        this(id, name, email, hourlyRate, new String[0]);    // constructor chaining
    }

    // ... and with skills (varargs = any number of skills)
    public Freelancer(String id, String name, String email, double hourlyRate, String... skills) {
        super(id, name, email);                              // call parent constructor
        setHourlyRate(hourlyRate);
        addSkills(skills);
    }

    public void addSkills(String... newSkills) {
        for (String s : newSkills) {
            if (!s.trim().isEmpty() && !hasSkill(s)) {
                skills.add(s.trim());
            }
        }
    }

    public boolean hasSkill(String skill) {
        for (String s : skills) {
            if (s.equalsIgnoreCase(skill.trim())) return true;
        }
        return false;
    }

    public void setHourlyRate(double rate) {
        if (rate <= 0) throw new IllegalArgumentException("Hourly rate must be positive");
        this.hourlyRate = rate;
    }

    public double getHourlyRate() { return hourlyRate; }
    public ArrayList<String> getSkills() { return skills; }

    @Override
    public String getRole() { return "Freelancer"; }

    @Override
    public String toString() {
        return super.toString() + String.format(" Rs.%.0f/hr  %s", hourlyRate, skills);
    }
}
