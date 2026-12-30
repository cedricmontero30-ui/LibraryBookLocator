package librarybooklocator;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import librarybooklocator.ui.LoginFrame;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        String chosen = System.getProperty("lbl.db");
        Path database = chosen != null ? Paths.get(chosen) : projectFolder().resolve("library.db");
        LoginFrame.start(database);
    }

    private static Path projectFolder() {
        try {
            Path code = Paths.get(Main.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path folder = Files.isRegularFile(code) ? code.getParent() : code;
            Path parent = folder == null ? null : folder.getParent();
            if (parent != null && (Files.exists(parent.resolve(".project")) || Files.isDirectory(parent.resolve("lib")))) {
                return parent;
            }
        } catch (Exception e) {
        }
        return Paths.get("").toAbsolutePath();
    }
}
