import java.util.ArrayList;

// A task can have sub-tasks, so some methods call themselves (recursion).
public class Task {
    private String id;
    private String title;
    private double estimatedHours;
    private double loggedHours = 0;
    private boolean done = false;
    private ArrayList<Task> subtasks = new ArrayList<>();

    public Task(String id, String title, double estimatedHours) {
        this.id = id;
        this.title = title;
        this.estimatedHours = estimatedHours;
    }

    public Task(String id, String title) {     // overloaded: default 1 hour
        this(id, title, 1.0);
    }

    public Task addSubtask(String title, double hours) {
        Task sub = new Task(id + "." + (subtasks.size() + 1), title, hours);
        subtasks.add(sub);
        return sub;
    }

    public void logHours(double hours) {
        if (hours <= 0) throw new IllegalArgumentException("Hours must be positive");
        loggedHours += hours;
    }

    public void markDone() { done = true; }

    // ---------- recursion: task + all its sub-tasks ----------
    public double totalEstimated() {
        double total = estimatedHours;
        for (Task t : subtasks) total += t.totalEstimated();
        return total;
    }

    public double totalLogged() {
        double total = loggedHours;
        for (Task t : subtasks) total += t.totalLogged();
        return total;
    }

    public int countAll() {
        int n = 1;
        for (Task t : subtasks) n += t.countAll();
        return n;
    }

    public int countDone() {
        int n = done ? 1 : 0;
        for (Task t : subtasks) n += t.countDone();
        return n;
    }

    // Search this task and its children. Returns null if not found.
    public Task find(String taskId) {
        if (id.equalsIgnoreCase(taskId)) return this;
        for (Task t : subtasks) {
            Task found = t.find(taskId);
            if (found != null) return found;
        }
        return null;
    }

    // Build a text tree. depth = how far to indent.
    public void buildTree(StringBuilder sb, int depth) {
        sb.append("  ".repeat(depth));
        sb.append(String.format("[%s] %s - %.1fh est, %.1fh logged, %s%n",
                id, title, estimatedHours, loggedHours, done ? "DONE" : "open"));
        for (Task t : subtasks) t.buildTree(sb, depth + 1);
    }

    public String getId() { return id; }
}
