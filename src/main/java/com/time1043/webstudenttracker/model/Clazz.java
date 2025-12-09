package com.time1043.webstudenttracker.model;

import java.util.ArrayList;
import java.util.List;

public class Clazz {
    private int id;
    private String name;
    private List<Course> courses;  // For displaying associated courses (m:n relationship)

    public Clazz(int id, String name) {
        this.id = id;
        this.name = name;
        this.courses = new ArrayList<>();
    }

    public Clazz(int id, String name, List<Course> courses) {
        this.id = id;
        this.name = name;
        this.courses = courses;
    }

    public Clazz(String name) {
        this.name = name;
        this.courses = new ArrayList<>();
    }

    public Clazz() {
        this.courses = new ArrayList<>();
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCourses(List<Course> courses) {
        this.courses = courses;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Course> getCourses() {
        return courses;
    }

    // Helper method to get course names as comma-separated string
    public String getCourseNames() {
        if (courses == null || courses.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < courses.size(); i++) {
            sb.append(courses.get(i).getName());
            if (i < courses.size() - 1) {
                sb.append(", ");
            }
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return "Clazz{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", courses=" + courses +
                '}';
    }
}
