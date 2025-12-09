package com.time1043.webstudenttracker.model;

public class Course {
    private int id;
    private String name;
    private int teacherId;
    private String teacherName;  // For displaying the associated teacher name

    public Course(int id, String name, int teacherId) {
        this.id = id;
        this.name = name;
        this.teacherId = teacherId;
    }

    public Course(int id, String name, int teacherId, String teacherName) {
        this.id = id;
        this.name = name;
        this.teacherId = teacherId;
        this.teacherName = teacherName;
    }

    public Course(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public Course(String name, int teacherId) {
        this.name = name;
        this.teacherId = teacherId;
    }

    public Course() {
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    @Override
    public String toString() {
        return "Course{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", teacherId=" + teacherId +
                ", teacherName='" + teacherName + '\'' +
                '}';
    }
}
