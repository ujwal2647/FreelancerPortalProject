import java.time.LocalDate;
import java.util.ArrayList;

public class Project implements Billable {
    private String id;
    private String title;
    private Client client;
    private double budget;
    private LocalDate deadline;
    private Status status = Status.PROPOSED;
    private Freelancer freelancer;            // null until assigned
    private double billedAmount = 0;
    private int taskCounter = 0;
    private ArrayList<Task> tasks = new ArrayList<>();

    public Project(String id, String title, Client client, double budget, LocalDate deadline) {
        this.id = id;
        this.title = title;
        this.client = client;
        this.budget = budget;
        this.deadline = deadline;
    }

    // ---------- tasks (method overloading: two addTask methods) ----------
    public Task addTask(String title, double hours) throws PortalException {
        if (status.isClosed()) throw new PortalException("Project is " + status.getLabel());
        taskCounter++;
        Task t = new Task("T" + taskCounter, title, hours);
        tasks.add(t);
        return t;
    }

    public Task addTask(String title) throws PortalException {
        return addTask(title, 1.0);
    }

    public Task findTask(String taskId) throws PortalException {
        for (Task t : tasks) {
            Task found = t.find(taskId);
            if (found != null) return found;
        }
        throw new PortalException("Task not found: " + taskId);
    }

    public Task addSubtask(String parentId, String title, double hours) throws PortalException {
        if (status.isClosed()) throw new PortalException("Project is " + status.getLabel());
        return findTask(parentId).addSubtask(title, hours);
    }

    // ---------- status rules ----------
    public void assignFreelancer(Freelancer f) throws PortalException {
        if (status.isClosed()) throw new PortalException("Project is " + status.getLabel());
        freelancer = f;
    }

    public void changeStatus(Status next) throws PortalException {
        if (!status.canMoveTo(next)) {
            throw new PortalException("Cannot move from " + status.getLabel() + " to " + next.getLabel());
        }
        if (next == Status.IN_PROGRESS && freelancer == null) {
            throw new PortalException("Assign a freelancer before starting the project");
        }
        if (next == Status.COMPLETED && getDoneCount() < getTaskCount()) {
            throw new PortalException("All tasks must be done before completing the project");
        }
        status = next;
    }

    // ---------- calculations ----------
    public int getTaskCount() {
        int n = 0;
        for (Task t : tasks) n += t.countAll();
        return n;
    }

    public int getDoneCount() {
        int n = 0;
        for (Task t : tasks) n += t.countDone();
        return n;
    }

    public double getLoggedHours() {
        double h = 0;
        for (Task t : tasks) h += t.totalLogged();
        return h;
    }

    public double getEstimatedHours() {
        double h = 0;
        for (Task t : tasks) h += t.totalEstimated();
        return h;
    }

    @Override
    public double calculateAmount() {         // earned = hours x rate
        if (freelancer == null) return 0;
        return getLoggedHours() * freelancer.getHourlyRate();
    }

    public double getUnbilled() { return calculateAmount() - billedAmount; }
    public void addBilled(double amount) { billedAmount += amount; }

    public boolean isOverdue() {
        return !status.isClosed() && deadline.isBefore(LocalDate.now());
    }

    public String getDetails() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%n=== %s : %s ===%n", id, title));
        sb.append(String.format("Client     : %s (%s)%n", client.getName(), client.getCompany()));
        sb.append(String.format("Freelancer : %s%n", freelancer == null ? "not assigned" : freelancer.getName()));
        sb.append(String.format("Status     : %s%s%n", status.getLabel(), isOverdue() ? "  (OVERDUE!)" : ""));
        sb.append(String.format("Deadline   : %s%n", deadline));
        sb.append(String.format("Budget     : %s | Billed: %s | Unbilled: %s%n",
                money(budget), money(billedAmount), money(getUnbilled())));
        sb.append(String.format("Hours      : %.1f logged / %.1f estimated%n", getLoggedHours(), getEstimatedHours()));
        sb.append(String.format("Progress   : %d of %d tasks done%n", getDoneCount(), getTaskCount()));
        if (tasks.isEmpty()) {
            sb.append("  (no tasks yet)\n");
        }
        for (Task t : tasks) t.buildTree(sb, 1);
        return sb.toString();
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public Status getStatus() { return status; }
    public Freelancer getFreelancer() { return freelancer; }
    public double getBudget() { return budget; }
    public LocalDate getDeadline() { return deadline; }

    @Override
    public String toString() {
        return String.format("%-4s %-24s %-12s %s  Rs.%,.0f  %s", id, title, status.getLabel(),
                deadline, budget, freelancer == null ? "-" : freelancer.getName());
    }
}
