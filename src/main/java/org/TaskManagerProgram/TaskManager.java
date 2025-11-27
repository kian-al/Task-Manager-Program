package org.TaskManagerProgram;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@CommandLine.Command(
        name = "task-manager",
        mixinStandardHelpOptions = true,
        version = "1.0",
        description = "A simple task manager to add, list, and complete tasks."
)
public class TaskManager implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(TaskManager.class);
    private static final String FILE_NAME = "tasks.dat";

    static int nextId = 1;
    List<Task> tasks = new ArrayList<>();

    @CommandLine.Option(names = {"--add", "-a"}, description = "Add a new task")
    private String addDescription;

    @CommandLine.Option(names = {"--done", "-d"}, description = "Mark a task as done by ID")
    private int doneId;

    @CommandLine.Option(names = {"--list", "-l"}, description = "List all tasks")
    private boolean listRequested;

    public void addTask(String description) {
        if (StringUtils.isBlank(description)) {
            System.out.println("Error: Task description cannot be empty.");
            return;
        }
        Task newTask = new Task(nextId++, description);
        tasks.add(newTask);
        saveTasksToFile();
        System.out.println("Task added successfully.");
        logger.info("Task added: {}", description);
    }

    public void markTaskAsDone(int taskId) {
        Task task = findTaskById(taskId);
        if (task == null) {
            System.out.println("Error: Invalid task ID.");
            return;
        }
        task.markAsDone();
        saveTasksToFile();
        System.out.println("Task marked as done.");
        logger.info("Task marked done: {}", taskId);
    }

    public void listTasks() {
        if (tasks.isEmpty()) {
            System.out.println("No tasks available.");
            return;
        }
        tasks.forEach(System.out::println);
        logger.info("Tasks listed.");
    }

    private void saveTasksToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(Paths.get(FILE_NAME)))) {
            oos.writeObject(tasks);
        } catch (IOException e) {
            logger.error("Failed to save tasks to file", e);
        }
    }

    private void loadTasksFromFile() {
        File file = new File(FILE_NAME);
        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(Paths.get(FILE_NAME)))) {
                tasks = (List<Task>) ois.readObject();
                if (!tasks.isEmpty()) {
                    nextId = tasks.get(tasks.size() - 1).getId() + 1;
                }
            } catch (IOException | ClassNotFoundException e) {
                logger.error("Failed to load tasks from file", e);
            }
        }
    }

    private Task findTaskById(int id) {
        return tasks.stream().filter(task -> task.getId() == id).findFirst().orElse(null);
    }

    @Override
    public void run() {
        loadTasksFromFile();
        if (addDescription!=null){
            addTask(addDescription);
        } else if (doneId>0) {
            markTaskAsDone(doneId);
        } else if (listRequested) {
            listTasks();
        } else {
            System.out.println("Please use one of the options: --add, --done, --list");
        }
    }
}
