package model;

import java.util.HashSet;
import java.util.Set;

public class Student {
    private final int id;
    private final String name;
    private final Set<Course> enrolledCourses;

    public Student(int id, String name) {
        this.id = id;
        this.name = name;
        this.enrolledCourses = new HashSet<>();
    }

    public int getId() { return id; }

    public String getName() { return name; }

    public Set<Course> getEnrolledCourses() { return enrolledCourses; }

    public void enrollInCourse(Course course) {
        enrolledCourses.add(course);
    }

    public void dropCourse(Course course) {
        enrolledCourses.remove(course);
    }

    @Override
    public String toString() {
        return name + " (ID: " + id + ")";
    }
}
