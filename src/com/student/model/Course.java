package com.student.model;

public class Course {
    private String id;
    private String name;
    private double credit;
    private String teacher;

    public Course() {}

    public Course(String id, String name, double credit, String teacher) {
        this.id = id;
        this.name = name;
        this.credit = credit;
        this.teacher = teacher;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getCredit() {
        return credit;
    }

    public void setCredit(double credit) {
        this.credit = credit;
    }

    public String getTeacher() {
        return teacher;
    }

    public void setTeacher(String teacher) {
        this.teacher = teacher;
    }


}
