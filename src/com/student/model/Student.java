package com.student.model;

public class Student {
    private String id;
    private String name;
    private String gender;
    private String calssName;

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

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getCalssName() {
        return calssName;
    }

    public void setCalssName(String calssName) {
        this.calssName = calssName;
    }

    public Student(){}

    public Student(String id, String name, String gender, String calssName){
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.calssName = calssName;
    }

}
