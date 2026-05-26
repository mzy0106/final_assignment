package com.student.service;

import com.student.model.Score;
import com.student.util.DBUtil;

import javax.xml.transform.Result;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ScoreService {

    //录入成绩
    public boolean addScore(Score s) {
        String sql = "insert into score(student_id, course_id, score,semester) values(?,?,?,?)";
        try(
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
        ){
            pstmt.setString(1, s.getStudentId());
            pstmt.setString(2, s.getCourseId());
            pstmt.setDouble(3, s.getScore());
            pstmt.setString(4, s.getSemester());
            return pstmt.executeUpdate() > 0;
        }catch(SQLException e){
            e.printStackTrace();
            return false;
        }
    }

    //根据学生id查询全部成绩
    public List<Score> getAllScoreByStudentId(String studentId) {
        List<Score> list = new ArrayList<>();
        String sql = "SELECT s.student_id, s.course_id, c.name AS course_name, s.score, s.semester "
                + "FROM score s " + "JOIN course c ON s.course_id = c.id " + "WHERE s.student_id = ?";
        try(
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ){
            pstmt.setString(1, studentId);
            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    Score s = new Score();
                    s.setStudentId(rs.getString("student_id"));
                    s.setCourseId(rs.getString("course_id"));
                    s.setCourseName(rs.getString("course_name"));
                    s.setScore(rs.getDouble("score"));
                    s.setSemester(rs.getString("semester"));
                    list.add(s);
                }
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
        return list;
    }

}
