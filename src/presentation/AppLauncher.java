package presentation;

import application.LabService;

public class AppLauncher {
    public static void main(String[] args) {
        String mode = "gui";
        if (args.length > 0) {
            mode = args[0].toLowerCase().replace("--", "");
        }
        if (mode.equals("cli") || mode.equals("console") || mode.equals("c")) {
            CLIRunner.run();
        } else {
            GUIRunner.run();
        }
    }
}
