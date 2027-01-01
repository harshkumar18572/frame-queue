import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.swing.SwingUtilities;

public class FrameTest {
    static int checks;

    static void check(boolean ok, String name) {
        if (!ok) {
            throw new AssertionError(name);
        }
        checks++;
    }

    static void reject(ShotList list, String input) {
        String before = list.overview();
        try {
            list.add(input);
            throw new AssertionError("Unexpected addition");
        } catch (IllegalArgumentException expected) {
            check(before.equals(list.overview()), "rejected input changed the plan");
        }
    }

    static void rules() {
        ShotList list = new ShotList();
        list.markTaken();
        list.holdNext();
        list.undoLastPhoto();
        check(list.instruction().equals("Add your first group"), "empty is not finished");
        list.add("  Group    A ");
        check(list.nextGroup().equals("Group A"), "space cleanup");
        reject(list, "group a");
        reject(list, "");
        reject(list, "  ");
        reject(list, "<invalid>");
        reject(list, "A".repeat(25));
        list.add("B");
        list.add("C");
        list.holdNext();
        list.holdNext();
        list.markTaken();
        check(list.instruction().equals("Find the groups on hold"), "all remaining on hold");
        list.markTaken();
        check(list.progress().equals("1 of 3 taken   /   2 on hold"), "no phantom capture");
        list.bringBack("Unknown");
        check(list.nextGroup() == null, "unknown return ignored");
        list.bringBack("B");
        check(list.nextGroup().equals("B"), "second held group returns");
        list.bringBack("Group A");
        check(list.nextGroup().equals("Group A"), "original priority restored");
        list.markTaken();
        list.undoLastPhoto();
        check(list.nextGroup().equals("Group A"), "undo follows capture order");
        list.markTaken();
        list.markTaken();
        check(list.instruction().equals("All photos taken"), "finished");
        reject(list, "C");
        list.add("D");
        check(list.nextGroup().equals("D"), "late addition after completion");
    }

    static void demo(List<String> sample, String expected) {
        FrameApp app = new FrameApp();
        app.clear.doClick();
        check(!app.done.isEnabled() && !app.back.isEnabled(), "empty buttons");
        for (String group : sample) {
            app.group.setText(group);
            app.add.doClick();
        }
        String log = app.prompt.getText();
        app.hold.doClick();
        log += "\n" + app.prompt.getText();
        app.done.doClick();
        log += "\n" + app.prompt.getText();
        app.back.doClick();
        log += "\n" + app.prompt.getText();
        app.done.doClick();
        log += "\n" + app.prompt.getText();
        app.done.doClick();
        log += "\n" + app.prompt.getText() + "\n" + app.progress.getText();
        System.out.println(log);
        check(log.equals(expected), "sample matches every step");
        check(!app.done.isEnabled() && !app.hold.isEnabled(), "finished buttons");
        app.undo.doClick();
        check(app.prompt.getText().equals("Call Friends"), "undo reopens session");
        app.demo.doClick();
        app.hold.doClick();
        app.hold.doClick();
        app.held.setSelectedIndex(1);
        app.back.doClick();
        check(app.prompt.getText().equals("Call Couple + cousins"), "specific group returned");
        app.hold.doClick();
        app.hold.doClick();
        check(!app.done.isEnabled() && app.back.isEnabled(), "blocked until someone returns");
        app.clear.doClick();
        app.group.setText("W".repeat(24));
        app.group.postActionEvent();
        check(app.prompt.getText().equals("Call " + "W".repeat(24)), "longest label via Enter");
        app.panel.setSize(app.panel.getPreferredSize());
        app.panel.addNotify();
        app.panel.validate();
        check(app.prompt.getWidth() >= app.prompt.getPreferredSize().width, "label fits on panel");
        app.panel.removeNotify();
        app.group.setText("w".repeat(24));
        app.add.doClick();
        check(app.note.getText().contains("already"), "duplicate feedback");
        app.demo.doClick();
        check(app.prompt.getText().equals("Call Couple + parents") && !app.undo.isEnabled(),
              "demo reset");
    }

    public static void main(String[] args) throws Exception {
        List<String> sample = Files.readAllLines(Path.of("sample.txt"));
        String expected = Files.readString(Path.of("expected.txt")).strip().replace("\r\n", "\n");
        rules();
        SwingUtilities.invokeAndWait(() -> demo(sample, expected));
        System.out.println(checks + " checks passed");
    }
}
