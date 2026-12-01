// Abstract parent class for Freelancer and Client.
public abstract class Person {
    private static int totalPeople = 0;       // static: shared by all objects

    private String id;
    private String name;
    private String email;

    public Person(String id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
        totalPeople++;
    }

    public abstract String getRole();         // children must write this

    public static int getTotalPeople() { return totalPeople; }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return String.format("%-4s %-16s %-24s", id, name, email);
    }
}
