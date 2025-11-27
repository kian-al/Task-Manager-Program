package org.TaskManagerProgram;

import picocli.CommandLine;

public class Main {
    public static void main(String[] args) {
        int exitCode = new CommandLine(new TaskManager()).execute("--list");
        System.exit(exitCode);
    }

}
