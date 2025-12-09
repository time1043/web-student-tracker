package com.time1043.webstudenttracker.model;

public class Student {
    private int id;
    private String fullname;
    private String email;
    private String password;
    private int clazzId;
    private String clazzName;  // For displaying the associated clazz name

    public Student(int id, String fullname, String email) {
        this.id = id;
        this.fullname = fullname;
        this.email = email;
    }

    public Student(int id, String fullname, String email, int clazzId) {
        this.id = id;
        this.fullname = fullname;
        this.email = email;
        this.clazzId = clazzId;
    }

    public Student(int id, String fullname, String email, int clazzId, String clazzName) {
        this.id = id;
        this.fullname = fullname;
        this.email = email;
        this.clazzId = clazzId;
        this.clazzName = clazzName;
    }

    public Student(int id, String fullname, String email, String password) {
        this.id = id;
        this.fullname = fullname;
        this.email = email;
        this.password = password;
    }

    public Student(int id, String fullname, String email, String password, int clazzId) {
        this.id = id;
        this.fullname = fullname;
        this.email = email;
        this.password = password;
        this.clazzId = clazzId;
    }

    public Student(String fullname, String email) {
        this.fullname = fullname;
        this.email = email;
    }

    public Student(String fullname, String email, int clazzId) {
        this.fullname = fullname;
        this.email = email;
        this.clazzId = clazzId;
    }

    public Student(String fullname, String email, String password) {
        this.fullname = fullname;
        this.email = email;
        this.password = password;
    }

    public Student(String fullname, String email, String password, int clazzId) {
        this.fullname = fullname;
        this.email = email;
        this.password = password;
        this.clazzId = clazzId;
    }

    public Student() {
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setClazzId(int clazzId) {
        this.clazzId = clazzId;
    }

    public void setClazzName(String clazzName) {
        this.clazzName = clazzName;
    }

    public int getId() {
        return id;
    }

    public String getFullname() {
        return fullname;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public int getClazzId() {
        return clazzId;
    }

    public String getClazzName() {
        return clazzName;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", fullname='" + fullname + '\'' +
                ", email='" + email + '\'' +
                ", clazzId=" + clazzId +
                ", clazzName='" + clazzName + '\'' +
                '}';
    }
}
