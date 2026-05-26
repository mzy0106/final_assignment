package com.student.service;

import com.student.model.Course;
import com.student.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CourseService {
    //添加课程
    public boolean addCourse(Course c) {
        String sql = "insert into course(id, name, credit, teacher) values(?,?,?,?)";

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, c.getId());
            pstmt.setString(2, c.getName());
            pstmt.setDouble(3, c.getCredit());
            pstmt.setString(4, c.getTeacher());

            return pstmt.executeUpdate() > 0; // 执行插入，返回值>0表示成功 (数据库中受影响的行数)
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    //按课程号删除课程
    public boolean deleteCourse(String id) {
        String sql = "delete from course where id = ?";

        try(Connection conn = DBUtil.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setString(1, id);
            return pstmt.executeUpdate() > 0;
        }catch(SQLException e){
            e.printStackTrace();
            return false;
        }
    }

    //修改课程信息
    public boolean updateCourse(Course c){
        String sql = "update course set name = ?,credit = ?,teacher = ? where id = ?";
        try(Connection conn = DBUtil.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setString(1, c.getName());
            pstmt.setDouble(2, c.getCredit());
            pstmt.setString(3, c.getTeacher());
            pstmt.setString(4, c.getId());

            return pstmt.executeUpdate() > 0;
        }catch(SQLException e){
            e.printStackTrace();
            return false;
        }
    }

    //查询所有课程
    public List<Course> getAllCourses(){
        List<Course> list = new ArrayList<>();
        String sql = "select * from course";
        try(Connection conn = DBUtil.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql);
        ResultSet rs = pstmt.executeQuery())// 执行查询，返回结果集
        {
            while(rs.next()){
                Course c = new Course();
                //从结果集获取数据
                c.setId(rs.getString("id"));
                c.setName(rs.getString("name"));
                c.setCredit(rs.getDouble("credit"));
                c.setTeacher(rs.getString("teacher"));
                list.add(c);
            }
        }catch (SQLException e){
            e.printStackTrace();
        }
        return list;
    }

    //按课程号查询课程
    public Course getCourseById(String id){
        String sql = "select * from course where id = ?";
        try(Connection conn = DBUtil.getConnection();
        PreparedStatement pstmt = conn.prepareStatement(sql)){
            pstmt.setString(1, id);
            try(ResultSet rs = pstmt.executeQuery()){
                if(rs.next()){
                    Course c = new Course();
                    c.setId(rs.getString("id"));
                    c.setName(rs.getString("name"));
                    c.setCredit(rs.getDouble("credit"));
                    c.setTeacher(rs.getString("teacher"));
                    return c;
                }
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
        return null;
    }

}

