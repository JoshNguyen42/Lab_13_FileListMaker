// Java
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Scanner;

public class FileListMaker {

    private static final Scanner in = new Scanner(System.in);
    private static final String MENU_PROMPT = "A - Add  D - Delete  I - Insert  M - Move  O - Open  S - Save  C - Clear  V - View  Q - Quit";
    private static ArrayList<String> lines = new ArrayList<>();
    private static Path currentFile = null;
    private static boolean needsToBeSaved = false;

    public static void main(String[] args) {
        boolean done = false;
        String cmd;

        do {
            showList();
            showMenu();
            cmd = SafeInput.getRegExString(in, "Enter Menu Choice: ", "[AaDdIiMmOoSsCcVvQq]").toUpperCase();

            try {
                switch (cmd) {
                    case "A":
                        addItem();
                        break;
                    case "D":
                        deleteItem();
                        break;
                    case "I":
                        insertItem();
                        break;
                    case "M":
                        moveItem();
                        break;
                    case "O":
                        openFilePrompt();
                        break;
                    case "S":
                        savePrompt();
                        break;
                    case "C":
                        clearList();
                        break;
                    case "V":
                        viewList();
                        break;
                    case "Q":
                        done = quitPrompt();
                        break;
                }
            } catch (IOException ex) {
                System.out.println("File error: " + ex.getMessage());
            }

        } while (!done);
    }

    private static void showList() {
        System.out.println("------------------------------------------------------------------");
        System.out.println("Current file: " + (currentFile == null ? "[none]" : currentFile.toString()) +
                "   Unsaved changes: " + (needsToBeSaved ? "YES" : "NO"));
        System.out.println("------------------------------------------------------------------");
        if (lines.isEmpty()) {
            System.out.println("[empty]");
        } else {
            for (int i = 0; i < lines.size(); i++) {
                System.out.printf("%3d: %s%n", i + 1, lines.get(i));
            }
        }
    }

    private static void showMenu() {
        System.out.println("------------------------------------------------------------------");
        System.out.println(MENU_PROMPT);
        System.out.println("------------------------------------------------------------------");
    }

    private static void addItem() {
        String item = SafeInput.getNonZeroLenString(in, "Enter item to add: ");
        lines.add(item);
        needsToBeSaved = true;
    }

    private static void deleteItem() {
        if (lines.isEmpty()) {
            System.out.println("List is empty, nothing to delete.");
            return;
        }
        int idx = SafeInput.getRangedInt(in, "Enter item number to delete: ", 1, lines.size()) - 1;
        String removed = lines.remove(idx);
        System.out.println("Removed: " + removed);
        needsToBeSaved = true;
    }

    private static void insertItem() {
        String item = SafeInput.getNonZeroLenString(in, "Enter item to insert: ");
        int pos = SafeInput.getRangedInt(in, "Enter position to insert at: ", 1, lines.size() + 1) - 1;
        lines.add(pos, item);
        needsToBeSaved = true;
    }

    private static void moveItem() {
        if (lines.size() < 2) {
            System.out.println("Need at least two items to move.");
            return;
        }
        int from = SafeInput.getRangedInt(in, "Enter item number to move: ", 1, lines.size()) - 1;
        int to = SafeInput.getRangedInt(in, "Enter new position for that item: ", 1, lines.size()) - 1;
        if (from == to) {
            System.out.println("No change.");
            return;
        }
        String item = lines.remove(from);
        // adjust insertion index if removal shifted indices
        if (from < to) {
            lines.add(to, item);
        } else {
            lines.add(to, item);
        }
        needsToBeSaved = true;
    }

    private static void viewList() {
        // showList already displays; call it again for explicit view
        showList();
    }

    private static void clearList() {
        if (lines.isEmpty()) {
            System.out.println("List already empty.");
            return;
        }
        boolean ok = SafeInput.getYNConfirm(in, "Are you sure you want to clear the current list? (y/n): ");
        if (ok) {
            lines.clear();
            needsToBeSaved = true;
            System.out.println("List cleared.");
        } else {
            System.out.println("Clear canceled.");
        }
    }

    private static void openFilePrompt() throws IOException {
        if (needsToBeSaved) {
            boolean saveNow = SafeInput.getYNConfirm(in, "You have unsaved changes. Save before opening another file? (y/n): ");
            if (saveNow) {
                if (!savePrompt()) {
                    // if user canceled savePrompt (returns false), abort open
                    System.out.println("Open aborted.");
                    return;
                }
            }
        }
        String fname = SafeInput.getNonZeroLenString(in, "Enter filename to open (without extension): ");
        Path p = Paths.get(ensureTxt(fname));
        ArrayList<String> loaded = FileUtils.loadFile(p);
        lines = loaded;
        currentFile = p;
        needsToBeSaved = false;
        System.out.println("Loaded " + p);
    }

    private static boolean savePrompt() throws IOException {
        if (currentFile == null) {
            String fname = SafeInput.getNonZeroLenString(in, "Enter filename to save as (without extension): ");
            currentFile = Paths.get(ensureTxt(fname));
        }
        FileUtils.saveFile(currentFile, lines);
        needsToBeSaved = false;
        System.out.println("Saved to " + currentFile);
        return true;
    }

    private static boolean quitPrompt() throws IOException {
        if (!needsToBeSaved) {
            boolean confirm = SafeInput.getYNConfirm(in, "Are you sure you want to quit? (y/n): ");
            return confirm;
        }
        boolean saveNow = SafeInput.getYNConfirm(in, "You have unsaved changes. Save before exit? (y/n): ");
        if (saveNow) {
            if (savePrompt()) {
                return true;
            } else {
                return false;
            }
        } else {
            boolean abandon = SafeInput.getYNConfirm(in, "Discard changes and quit? (y/n): ");
            return abandon;
        }
    }

    private static String ensureTxt(String name) {
        if (name.toLowerCase().endsWith(".txt")) {
            return name;
        }
        return name + ".txt";
    }
}