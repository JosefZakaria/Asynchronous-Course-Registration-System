package model;

import controller.Controller;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;

public class Simulator {
    private final RegistrationService registrationService;
    private final Controller controller;
    private final List<Student> students = new ArrayList<>();
    private final List<Course> courseList = new ArrayList<>();

    public Simulator(Controller controller) {
        this.controller = controller;
        this.registrationService = new RegistrationService(controller);
        initializeCourses();
        initializeStudents();
    }

    private void initializeCourses() {
        Course course1 = new Course("C1", "Algorithms", 10);
        Course course2 = new Course("C2", "Data Structures", 12);
        Course course3 = new Course("C3", "Databases", 8);

        courseList.addAll(List.of(course1, course2, course3));

        for (Course course : courseList) {
            registrationService.addCourse(course);
        }

        controller.updateView("Kurser initierade:");
        for (Course c : courseList) {
            controller.updateView(c.getName() + " (kapacitet: " + c.getCapacity() + ")");
        }
    }

    private void initializeStudents() {
        for (int i = 1; i <= 100; i++) {
            students.add(new Student(i, "Student " + i));
        }
        controller.updateView("100 studenter skapade.");
    }

    public void startSimulation() {
        controller.updateView("Registrering påbörjas...");
        registerStudentsAsync(() -> {
            controller.updateView("Alla registreringsförsök är nu påbörjade.");
            simulateDropouts();  // När alla registreringar startats
        });
    }

    private void registerStudentsAsync(Runnable onComplete) {
        List<CompletableFuture<Void>> tasks = new ArrayList<>();

        for (Student student : students) {
            CompletableFuture<Void> task = CompletableFuture.runAsync(() -> {
                try {
                    Thread.sleep(ThreadLocalRandom.current().nextInt(50, 150)); // simulera delay
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                // välj en slumpmässig kurs
                Course course = courseList.get(ThreadLocalRandom.current().nextInt(courseList.size()));
                registrationService.registerStudentAsync(student, course.getId());
            });

            tasks.add(task);
        }

        // När alla registreringar är initierade, kör vidare
        CompletableFuture.allOf(tasks.toArray(new CompletableFuture[0]))
                .thenRun(onComplete);


    }

    private void simulateDropouts() {
        controller.updateView("Startar avhopp för 5 slumpmässiga studenter...");

        int drops = 0;
        Set<Integer> chosen = new HashSet<>();

        List<CompletableFuture<Void>> dropTasks = new ArrayList<>();

// Samla alla asynkrona avhopp i en lista
        while (drops < 5) {
            int index = ThreadLocalRandom.current().nextInt(students.size());
            if (chosen.contains(index)) continue;

            Student student = students.get(index);
            if (!student.getEnrolledCourses().isEmpty()) {
                Course course = student.getEnrolledCourses().iterator().next();
                dropTasks.add(registrationService.dropStudentAsync(student, course.getId()));
                chosen.add(index);
                drops++;
            }
        }

// Vänta tills alla avhopp är klara
        CompletableFuture.allOf(dropTasks.toArray(new CompletableFuture[0])).join();
        controller.updateView("5 studenter har hoppat av.");
        displayFinalStatus();

    }


    private void displayFinalStatus() {
        List<String> statusLines = new ArrayList<>();
        statusLines.add("=== Slutstatus per kurs ===");

        int totalEnrolled = 0;
        int totalWaiting = 0;

        for (Course c : courseList) {
            int enrolled = c.getEnrolledStudents().size();
            int waiting = c.getWaitlist().size();

            totalEnrolled += enrolled;
            totalWaiting += waiting;

            statusLines.add(c.getName() + ": " + enrolled + "/" + c.getCapacity());
            statusLines.add("Kö: " + waiting + " studenter");
        }

        int totalActive = totalEnrolled + totalWaiting;
        int totalStudents = 100;
        int dropped = totalStudents - totalActive;

        statusLines.add(" ");
        statusLines.add("Totalt aktiva studenter: " + totalActive + " (efter " + dropped + " avhopp)");
        statusLines.add("Simulation Complete!");

        controller.updateStatusList(statusLines.toArray(new String[0]), true);
    }


}

