public class Client extends Person {
    private String company;

    public Client(String id, String name, String email, String company) {
        super(id, name, email);
        this.company = company;
    }

    public String getCompany() { return company; }

    @Override
    public String getRole() { return "Client"; }

    @Override
    public String toString() {
        return super.toString() + " " + company;
    }
}
