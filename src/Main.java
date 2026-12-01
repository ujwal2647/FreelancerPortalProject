import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Map;
import java.util.Scanner;

// Main class: shows the menu, reads input, calls Portal methods.
public class Main {
    static Scanner sc = new Scanner(System.in);
    static Portal portal = new Portal();

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("   FREELANCER PROJECT MANAGEMENT PORTAL");
        System.out.println("==========================================");
        portal.loadSampleData();      // demo data so you can try things at once

        mainLoop:
        while (true) {
            showMenu();
            int choice = readInt("Choose option", 0, 22);
            try {
                switch (choice) {
                    case 1 -> registerFreelancer();
                    case 2 -> printAll(portal.getFreelancers());
                    case 3 -> printAll(portal.findBySkill(readText("Skill")));
                    case 4 -> registerClient();
                    case 5 -> printAll(portal.getClients());
                    case 6 -> createProject();
                    case 7 -> printAll(portal.projectsByDeadline());
                    case 8 -> assignFreelancer();
                    case 9 -> changeStatus();
                    case 10 -> System.out.print(portal.findProject(readText("Project ID")).getDetails());
                    case 11 -> addTask();
                    case 12 -> addSubtask();
                    case 13 -> logHours();
                    case 14 -> markDone();
                    case 15 -> {
                        Invoice inv = portal.generateInvoice(readText("Project ID"));
                        System.out.println("  + Created " + inv);
                    }
                    case 16 -> {
                        portal.payInvoice(readText("Invoice ID"));
                        System.out.println("  + Invoice marked as paid");
                    }
                    case 17 -> printAll(portal.getInvoices());
                    case 18 -> dashboard();
                    case 19 -> workload();
                    case 20 -> printAll(portal.overdueProjects());
                    case 21 -> printAll(portal.searchProjects(readText("Keyword")));
                    case 22 -> {
                        String fid = readText("Freelancer ID");
                        printAll(portal.projectsOfFreelancer(fid));
                        System.out.printf("  Total earned: Rs. %,.2f%n", portal.earningsOf(fid));
                    }
                    case 0 -> {
                        System.out.println("Goodbye!");
                        break mainLoop;                     // labeled break
                    }
                    default -> System.out.println("Invalid choice");
                }
            } catch (PortalException e) {
                System.out.println("  X " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("  X Invalid value: " + e.getMessage());
            } finally {
                System.out.println("  ----");
            }
        }
    }

    static void showMenu() {
        System.out.println("\n----------------- MENU -----------------");
        System.out.println(" FREELANCERS : 1 Register   2 List all   3 Find by skill");
        System.out.println(" CLIENTS     : 4 Register   5 List all");
        System.out.println(" PROJECTS    : 6 Create   7 List   8 Assign freelancer");
        System.out.println("               9 Change status   10 Details + task tree");
        System.out.println(" TASKS       : 11 Add task   12 Add sub-task   13 Log hours   14 Mark done");
        System.out.println(" BILLING     : 15 Generate invoice   16 Pay invoice   17 List invoices");
        System.out.println(" REPORTS     : 18 Dashboard   19 Workload   20 Overdue projects");
        System.out.println("               21 Search projects   22 Freelancer projects + earnings");
        System.out.println(" 0 Exit");
    }

    // ---------------- actions ----------------
    static void registerFreelancer() throws PortalException {
        String name = readText("Name");
        String email = readEmail();
        double rate = readDouble("Hourly rate (Rs.)", 1);
        String[] skills = readText("Skills (comma separated)").split(",");
        Freelancer f = portal.registerFreelancer(name, email, rate, skills);
        System.out.println("  + Registered " + f.getName() + " with ID " + f.getId());
    }

    static void registerClient() {
        Client c = portal.registerClient(readText("Name"), readEmail(), readText("Company"));
        System.out.println("  + Registered client with ID " + c.getId());
    }

    static void createProject() throws PortalException {
        String title = readText("Project title");
        String clientId = readText("Client ID");
        double budget = readDouble("Budget (Rs.)", 1);
        LocalDate deadline = readDate("Deadline");
        Project p = portal.createProject(title, clientId, budget, deadline);
        System.out.println("  + Created project " + p.getId());
    }

    static void assignFreelancer() throws PortalException {
        portal.assignFreelancer(readText("Project ID"), readText("Freelancer ID"));
        System.out.println("  + Freelancer assigned");
    }

    static void changeStatus() throws PortalException {
        String id = readText("Project ID");
        System.out.println("  1 In Progress   2 Completed   3 Cancelled");
        Status next = switch (readInt("New status", 1, 3)) {
            case 1 -> Status.IN_PROGRESS;
            case 2 -> Status.COMPLETED;
            default -> Status.CANCELLED;
        };
        portal.findProject(id).changeStatus(next);
        System.out.println("  + Status changed to " + next.getLabel());
    }

    static void addTask() throws PortalException {
        Project p = portal.findProject(readText("Project ID"));
        Task t = p.addTask(readText("Task title"), readDouble("Estimated hours", 0.5));
        System.out.println("  + Added task " + t.getId());
    }

    static void addSubtask() throws PortalException {
        Project p = portal.findProject(readText("Project ID"));
        Task t = p.addSubtask(readText("Parent task ID (e.g. T1)"), readText("Sub-task title"),
                readDouble("Estimated hours", 0.5));
        System.out.println("  + Added sub-task " + t.getId());
    }

    static void logHours() throws PortalException {
        portal.logHours(readText("Project ID"), readText("Task ID"), readDouble("Hours worked", 0.1));
        System.out.println("  + Hours logged");
    }

    static void markDone() throws PortalException {
        Project p = portal.findProject(readText("Project ID"));
        p.findTask(readText("Task ID")).markDone();
        System.out.println("  + Task marked done");
    }

    static void dashboard() {
        System.out.println("  Freelancers : " + portal.getFreelancers().size());
        System.out.println("  Clients     : " + portal.getClients().size());
        System.out.println("  People total: " + Person.getTotalPeople());
        for (Map.Entry<Status, Integer> e : portal.countByStatus().entrySet()) {
            System.out.printf("  Projects %-12s: %d%n", e.getKey().getLabel(), e.getValue());
        }
        System.out.printf("  Revenue received : Rs. %,.2f%n", portal.totalPaid());
        System.out.printf("  Payments pending : Rs. %,.2f%n", portal.totalPending());
        System.out.println("  Skills available : " + portal.allSkills());
    }

    static void workload() {
        for (Map.Entry<String, Integer> e : portal.workload().entrySet()) {
            System.out.printf("  %-16s %d/%d active projects%n", e.getKey(), e.getValue(),
                    Portal.MAX_ACTIVE_PROJECTS);
        }
    }

    // Prints any list (generic method)
    static <T> void printAll(ArrayList<T> list) {
        if (list.isEmpty()) {
            System.out.println("  (nothing found)");
        }
        for (T item : list) System.out.println("  " + item);
    }

    // ---------------- reading input safely ----------------
    static String readText(String prompt) {
        while (true) {
            System.out.print("  " + prompt + ": ");
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("  ! Cannot be empty.");
        }
    }

    static int readInt(String prompt, int min, int max) {
        while (true) {
            try {
                int v = Integer.parseInt(readText(prompt));
                if (v >= min && v <= max) return v;
                System.out.println("  ! Enter " + min + " to " + max);
            } catch (NumberFormatException e) {
                System.out.println("  ! Not a valid number.");
            }
        }
    }

    static double readDouble(String prompt, double min) {
        while (true) {
            try {
                double v = Double.parseDouble(readText(prompt));
                if (v >= min) return v;
                System.out.println("  ! Must be at least " + min);
            } catch (NumberFormatException e) {
                System.out.println("  ! Not a valid number.");
            }
        }
    }

    static LocalDate readDate(String prompt) {
        while (true) {
            try {
                return LocalDate.parse(readText(prompt + " (yyyy-MM-dd)"));
            } catch (DateTimeParseException e) {
                System.out.println("  ! Use format yyyy-MM-dd, e.g. 2027-03-31");
            }
        }
    }

    static String readEmail() {
        while (true) {
            String s = readText("Email");
            if (s.contains("@") && s.contains(".")) return s;
            System.out.println("  ! Invalid email.");
        }
    }
}
