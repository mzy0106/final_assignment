package com.student.model;

public class Score {
    private String studentId;
    private String courseId;
    private double score;
    private String semester;
    private String courseName; //用于显示


    public Score() {
    }

    public Score(String studentId, String courseId, double score, String semester) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.score = score;
        this.semester = semester;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }
    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }


}
