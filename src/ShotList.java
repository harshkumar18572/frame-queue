import java.util.ArrayList;

public class ShotList {
    private final ArrayList<String> plan = new ArrayList<>();
    private final ArrayList<String> waiting = new ArrayList<>();
    private final ArrayList<String> taken = new ArrayList<>();

    public void add(String text) {
        String group = text.trim().replaceAll("\\s+", " ");
        if (!group.matches("[A-Za-z0-9][A-Za-z0-9 +&'-]{0,23}")) {
            throw new IllegalArgumentException("Use 1-24 characters, e.g. Couple + friends.");
        }
        for (String existing : plan) {
            if (existing.equalsIgnoreCase(group)) {
                throw new IllegalArgumentException("That group is already on the list.");
            }
        }
        plan.add(group);
    }

    public String nextGroup() {
        for (String group : plan) {
            if (!waiting.contains(group) && !taken.contains(group)) {
                return group;
            }
        }
        return null;
    }

    public void holdNext() {
        String group = nextGroup();
        if (group != null) {
            waiting.add(group);
        }
    }

    public void markTaken() {
        String group = nextGroup();
        if (group != null) {
            taken.add(group);
        }
    }

    // Keep the original plan intact so a returning group regains its place.
    public void bringBack(String group) {
        waiting.remove(group);
    }

    public void undoLastPhoto() {
        if (!taken.isEmpty()) {
            taken.remove(taken.size() - 1);
        }
    }

    public String[] heldGroups() {
        return waiting.toArray(new String[0]);
    }

    public String instruction() {
        String next = nextGroup();
        if (next != null) {
            return "Call " + next;
        }
        if (plan.isEmpty()) {
            return "Add your first group";
        }
        if (!waiting.isEmpty()) {
            return "Find the groups on hold";
        }
        return "All photos taken";
    }

    public String progress() {
        return taken.size() + " of " + plan.size() + " taken   /   " + waiting.size() + " on hold";
    }

    public String overview() {
        StringBuilder lines = new StringBuilder();
        String next = nextGroup();
        for (String group : plan) {
            String state = "Later";
            if (taken.contains(group)) {
                state = "Taken";
            } else if (waiting.contains(group)) {
                state = "On hold";
            } else if (group.equals(next)) {
                state = "Next";
            }
            lines.append(String.format("%-10s%s", state, group)).append('\n');
        }
        return lines.toString();
    }

    public boolean canUndo() {
        return !taken.isEmpty();
    }
}
