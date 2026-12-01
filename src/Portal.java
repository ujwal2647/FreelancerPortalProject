import java.time.LocalDate;
import java.util.*;

// All the business logic. Main.java only talks to the user and calls these methods.
public class Portal {
    public static final int MAX_ACTIVE_PROJECTS = 3;

    private ArrayList<Freelancer> freelancers = new ArrayList<>();
    private ArrayList<Client> clients = new ArrayList<>();
    private ArrayList<Project> projects = new ArrayList<>();
    private ArrayList<Invoice> invoices = new ArrayList<>();

    private int freelancerNo = 0, clientNo = 0, projectNo = 0, invoiceNo = 0;

    // ---------------- register ----------------
    public Freelancer registerFreelancer(String name, String email, double rate, String... skills)
            throws PortalException {
        for (Freelancer f : freelancers) {
            if (f.getEmail().equalsIgnoreCase(email)) {
                throw new PortalException("A freelancer with this email already exists");
            }
        }
        freelancerNo++;
        Freelancer f = new Freelancer("F" + freelancerNo, name, email, rate, skills);
        freelancers.add(f);
        return f;
    }

    public Client registerClient(String name, String email, String company) {
        clientNo++;
        Client c = new Client("C" + clientNo, name, email, company);
        clients.add(c);
        return c;
    }

    // ---------------- find by ID ----------------
    public Freelancer findFreelancer(String id) throws PortalException {
        for (Freelancer f : freelancers) if (f.getId().equalsIgnoreCase(id)) return f;
        throw new PortalException("Freelancer not found: " + id);
    }

    public Client findClient(String id) throws PortalException {
        for (Client c : clients) if (c.getId().equalsIgnoreCase(id)) return c;
        throw new PortalException("Client not found: " + id);
    }

    public Project findProject(String id) throws PortalException {
        for (Project p : projects) if (p.getId().equalsIgnoreCase(id)) return p;
        throw new PortalException("Project not found: " + id);
    }

    public Invoice findInvoice(String id) throws PortalException {
        for (Invoice i : invoices) if (i.getId().equalsIgnoreCase(id)) return i;
        throw new PortalException("Invoice not found: " + id);
    }

    // ---------------- projects ----------------
    public Project createProject(String title, String clientId, double budget, LocalDate deadline)
            throws PortalException {
        Client client = findClient(clientId);
        if (deadline.isBefore(LocalDate.now())) throw new PortalException("Deadline is in the past");
        projectNo++;
        Project p = new Project("P" + projectNo, title, client, budget, deadline);
        projects.add(p);
        return p;
    }

    public void assignFreelancer(String projectId, String freelancerId) throws PortalException {
        Project p = findProject(projectId);
        Freelancer f = findFreelancer(freelancerId);
        if (p.getFreelancer() != f && countActive(f) >= MAX_ACTIVE_PROJECTS) {
            throw new PortalException(f.getName() + " already has " + MAX_ACTIVE_PROJECTS + " active projects");
        }
        p.assignFreelancer(f);
    }

    public int countActive(Freelancer f) {
        int n = 0;
        for (Project p : projects) {
            if (p.getFreelancer() == f && !p.getStatus().isClosed()) n++;
        }
        return n;
    }

    public void logHours(String projectId, String taskId, double hours) throws PortalException {
        Project p = findProject(projectId);
        if (p.getStatus() != Status.IN_PROGRESS) {
            throw new PortalException("Hours can only be logged on an In Progress project");
        }
        p.findTask(taskId).logHours(hours);
    }

    // ---------------- billing ----------------
    public Invoice generateInvoice(String projectId) throws PortalException {
        Project p = findProject(projectId);
        if (p.getFreelancer() == null) throw new PortalException("No freelancer assigned");
        double amount = p.getUnbilled();
        if (amount <= 0) throw new PortalException("Nothing to bill - no unbilled hours");
        if (p.calculateAmount() > p.getBudget()) {
            throw new PortalException("Invoice would exceed the project budget");
        }
        invoiceNo++;
        Invoice inv = new Invoice("I" + invoiceNo, p.getId(), amount, LocalDate.now(), false);
        invoices.add(inv);
        p.addBilled(amount);
        return inv;
    }

    public void payInvoice(String invoiceId) throws PortalException {
        Invoice inv = findInvoice(invoiceId);
        if (inv.isPaid()) throw new PortalException("Invoice is already paid");
        invoices.set(invoices.indexOf(inv), inv.markPaid());   // replace with the new object
    }

    public double totalPaid() {
        double sum = 0;
        for (Invoice i : invoices) if (i.isPaid()) sum += i.getAmount();
        return sum;
    }

    public double totalPending() {
        double sum = 0;
        for (Invoice i : invoices) if (!i.isPaid()) sum += i.getAmount();
        return sum;
    }

    // ---------------- reports ----------------
    public ArrayList<Freelancer> findBySkill(String skill) {
        ArrayList<Freelancer> result = new ArrayList<>();
        for (Freelancer f : freelancers) if (f.hasSkill(skill)) result.add(f);
        return result;
    }

    public ArrayList<Project> projectsByDeadline() {
        ArrayList<Project> list = new ArrayList<>(projects);
        list.sort((a, b) -> a.getDeadline().compareTo(b.getDeadline()));   // lambda
        return list;
    }

    public ArrayList<Project> overdueProjects() {
        ArrayList<Project> result = new ArrayList<>();
        for (Project p : projects) if (p.isOverdue()) result.add(p);
        return result;
    }

    public Map<String, Integer> workload() {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (Freelancer f : freelancers) map.put(f.getName(), countActive(f));
        return map;
    }

    public Set<String> allSkills() {
        Set<String> skills = new TreeSet<>();
        for (Freelancer f : freelancers) {
            for (String s : f.getSkills()) skills.add(s.toLowerCase());
        }
        return skills;
    }

    public Map<Status, Integer> countByStatus() {
        Map<Status, Integer> map = new EnumMap<>(Status.class);
        for (Status s : Status.values()) map.put(s, 0);
        for (Project p : projects) map.put(p.getStatus(), map.get(p.getStatus()) + 1);
        return map;
    }

    // ---------------- search & summary (extra features) ----------------
    // Find projects whose title contains the keyword (not case sensitive)
    public ArrayList<Project> searchProjects(String keyword) {
        ArrayList<Project> result = new ArrayList<>();
        for (Project p : projects) {
            if (p.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(p);
            }
        }
        return result;
    }

    // All projects of one freelancer
    public ArrayList<Project> projectsOfFreelancer(String freelancerId) throws PortalException {
        Freelancer f = findFreelancer(freelancerId);
        ArrayList<Project> result = new ArrayList<>();
        for (Project p : projects) {
            if (p.getFreelancer() == f) result.add(p);
        }
        return result;
    }

    // How much money one freelancer has earned (hours x rate over all projects)
    public double earningsOf(String freelancerId) throws PortalException {
        double total = 0;
        for (Project p : projectsOfFreelancer(freelancerId)) {
            total += p.calculateAmount();
        }
        return total;
    }

    public ArrayList<Freelancer> getFreelancers() { return freelancers; }
    public ArrayList<Client> getClients() { return clients; }
    public ArrayList<Invoice> getInvoices() { return invoices; }

    // ---------------- demo data ----------------
    public void loadSampleData() {
        try {
            Freelancer f1 = registerFreelancer("Aarav Mehta", "aarav@mail.com", 800, "Java", "Spring", "SQL");
            registerFreelancer("Diya Nair", "diya@mail.com", 650, "UI Design", "Figma");
            registerFreelancer("Rohan Das", "rohan@mail.com", 700, "Java", "Android");
            Client c1 = registerClient("Sneha Rao", "sneha@shopkart.com", "ShopKart");
            registerClient("Imran Khan", "imran@fitlife.com", "FitLife");

            Project p = createProject("ShopKart Mobile App", c1.getId(), 120000, LocalDate.now().plusDays(45));
            assignFreelancer(p.getId(), f1.getId());
            Task t = p.addTask("Backend API", 30);
            p.addSubtask(t.getId(), "Login module", 8);
            p.addTask("Payment integration", 20);
            p.changeStatus(Status.IN_PROGRESS);
            p.findTask(t.getId()).logHours(12);
        } catch (PortalException e) {
            System.out.println("Could not load sample data: " + e.getMessage());
        }
    }
}
