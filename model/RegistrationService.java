package model;

import controller.Controller;

import java.util.Map;
import java.util.concurrent.*;

public class RegistrationService {
    private final Map<String, Course> courses = new ConcurrentHashMap<>();
    private final Map<String, Semaphore> courseLocks = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newCachedThreadPool();
    private final Controller controller;

    public RegistrationService(Controller controller) {
        this.controller = controller;
    }

    public void addCourse(Course course) {
        courses.put(course.getId(), course);
        courseLocks.put(course.getId(), new Semaphore(1));
    }

    public CompletableFuture<Void> registerStudentAsync(Student student, String courseId) {
        return CompletableFuture.runAsync(() -> {
            Course course = courses.get(courseId);
            if (course == null) {
                controller.updateStatusList("Kursen " + courseId + " finns inte.");
                return;
            }

            Semaphore lock = courseLocks.get(courseId);

            try {
                lock.acquire();

                if (!course.isFull()) {
                    course.enroll(student);
                    student.enrollInCourse(course);
                    controller.updateView(student + " registrerades i " + course.getName());
                } else {
                    course.addToWaitlist(student);
                    controller.updateView(student + " köades till " + course.getName());
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lock.release();
            }
        }, executor);
    }

    public CompletableFuture<Void> dropStudentAsync(Student student, String courseId) {
        return CompletableFuture.runAsync(() -> {
            Course course = courses.get(courseId);
            if (course == null) return;

            Semaphore lock = courseLocks.get(courseId);

            try {
                lock.acquire();

                if (course.getEnrolledStudents().contains(student)) {
                    course.drop(student);
                    student.dropCourse(course);
                    controller.updateView(student + " hoppade av kursen " + course.getName());

                    Student next = course.pollWaitlist();
                    if (next != null) {
                        course.enroll(next);
                        next.enrollInCourse(course);
                        controller.updateView(next + " flyttades från kö till " + course.getName());
                    }
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                lock.release();
            }
        }, executor);
    }

    public Map<String, Course> getCourses() {
        return courses;
    }

    public void shutdown() {
        executor.shutdown();
    }
}
