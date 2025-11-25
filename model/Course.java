package model;

import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArraySet;

public class Course {
    private final String id;
    private final String name;
    private final int capacity;

    private final Set<Student> enrolledStudents = new CopyOnWriteArraySet<>();
    private final Queue<Student> waitlist = new ConcurrentLinkedQueue<>();

    public Course(String id, String name, int capacity) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
    }

    public String getId() { return id; }

    public String getName() { return name; }

    public int getCapacity() { return capacity; }

    public Set<Student> getEnrolledStudents() { return enrolledStudents; }

    public Queue<Student> getWaitlist() { return waitlist; }

    public boolean isFull() {
        return enrolledStudents.size() >= capacity;
    }

    public void enroll(Student student) {
        enrolledStudents.add(student);
    }

    public void drop(Student student) {
        enrolledStudents.remove(student);
    }

    public void addToWaitlist(Student student) {
        waitlist.add(student);
    }

    public Student pollWaitlist() {
        return waitlist.poll();
    }

    @Override
    public String toString() {
        return name + " (" + enrolledStudents.size() + "/" + capacity + ")";
    }
}
