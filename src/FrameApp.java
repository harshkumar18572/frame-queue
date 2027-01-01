import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class FrameApp {
    private ShotList shots = new ShotList();
    final JPanel panel = new JPanel(new BorderLayout(0, 15));
    final JLabel prompt = label("", 22);
    final JLabel progress = label("", 15);
    final JTextArea board = new JTextArea(6, 54);
    final JTextField group = new JTextField();
    final JComboBox<String> held = new JComboBox<>();
    final JButton add = new JButton("Add group");
    final JButton hold = new JButton("Hold group");
    final JButton done = new JButton("Photo taken");
    final JButton back = new JButton("Group is back");
    final JButton undo = new JButton("Undo last photo");
    final JButton demo = new JButton("Load demo");
    final JButton clear = new JButton("New list");
    final JLabel note = label("", 14);

    FrameApp() {
        panel.setBorder(new EmptyBorder(22, 25, 22, 25));
        panel.setBackground(new Color(248, 247, 242));
        panel.add(header(), BorderLayout.NORTH);
        board.setEditable(false);
        board.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 17));
        board.setMargin(new Insets(12, 15, 12, 15));
        panel.add(new JScrollPane(board), BorderLayout.CENTER);
        panel.add(controls(), BorderLayout.SOUTH);
        bindButtons();
        start(true);
    }

    private static JLabel label(String text, int size) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, size));
        label.setForeground(new Color(40, 43, 63));
        return label;
    }

    private JPanel row(Component left, Component right) {
        JPanel line = new JPanel(new BorderLayout(10, 0));
        line.setOpaque(false);
        line.add(left, BorderLayout.CENTER);
        line.add(right, BorderLayout.EAST);
        return line;
    }

    private JPanel header() {
        JPanel top = new JPanel(new GridLayout(3, 1, 0, 8));
        top.setOpaque(false);
        top.add(row(label("Frame Queue", 25), progress));
        prompt.setForeground(new Color(0, 101, 85));
        top.add(prompt);
        done.setBackground(new Color(0, 101, 85));
        done.setForeground(Color.WHITE);
        top.add(row(label("Missing someone? Hold this group.", 14), row(hold, done)));
        return top;
    }

    private JPanel controls() {
        JPanel bottom = new JPanel(new GridLayout(4, 1, 0, 8));
        bottom.setOpaque(false);
        bottom.add(row(held, back));
        group.setFont(new Font("SansSerif", Font.PLAIN, 16));
        bottom.add(row(group, add));
        bottom.add(note);
        bottom.add(row(undo, row(clear, demo)));
        return bottom;
    }

    private void bindButtons() {
        hold.addActionListener(e -> { shots.holdNext(); update(); });
        done.addActionListener(e -> { shots.markTaken(); update(); });
        undo.addActionListener(e -> { shots.undoLastPhoto(); update(); });
        back.addActionListener(e -> {
            shots.bringBack((String) held.getSelectedItem());
            update();
        });
        add.addActionListener(e -> addGroup());
        group.addActionListener(e -> addGroup());
        clear.addActionListener(e -> start(false));
        demo.addActionListener(e -> start(true));
    }

    private void addGroup() {
        try {
            shots.add(group.getText());
            group.setText("");
            update();
        } catch (IllegalArgumentException error) {
            note.setText(error.getMessage());
        }
    }

    private void start(boolean example) {
        shots = new ShotList();
        if (example) {
            shots.add("Couple + parents");
            shots.add("Couple + cousins");
            shots.add("Friends");
        }
        group.setText("");
        update();
    }

    private void update() {
        prompt.setText(shots.instruction());
        board.setText(shots.overview());
        int position = board.getText().indexOf("Next ");
        board.setCaretPosition(Math.max(0, position));
        progress.setText(shots.progress());
        held.removeAllItems();
        for (String item : shots.heldGroups()) {
            held.addItem(item);
        }
        boolean hasHold = held.getItemCount() > 0;
        if (!hasHold) {
            held.addItem("No groups on hold");
        }
        held.setEnabled(hasHold);
        back.setEnabled(hasHold);
        hold.setEnabled(shots.nextGroup() != null);
        done.setEnabled(shots.nextGroup() != null);
        undo.setEnabled(shots.canUndo());
        note.setText("Use group labels only. New list and Load demo replace this session.");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame window = new JFrame("Frame Queue");
            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setContentPane(new FrameApp().panel);
            window.pack();
            window.setMinimumSize(window.getSize());
            window.setLocationRelativeTo(null);
            window.setVisible(true);
        });
    }
}
