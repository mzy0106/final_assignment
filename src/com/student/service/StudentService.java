package com.student.service;

import com.student.model.Student;
import com.mysql.cj.jdbc.Driver;
import com.student.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;



public class StudentService {

    //添加学生
    public boolean addStudent(Student s) {
        String sql = "insert into student(id, name, gender, class_name) values(?,?,?,?)";
        String userSql = "insert into user(username,password,role) values(?,'123','student')";
        try (
                Connection conn = DBUtil.getConnection();
            ){
            //开启事务,两张表同时成功或失败
            conn.setAutoCommit(false);
            try(PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setString(1, s.getId());
                pstmt.setString(2, s.getName());
                pstmt.setString(3, s.getGender());
                pstmt.setString(4, s.getCalssName());
                pstmt.executeUpdate();
            }
            try(PreparedStatement userStmt = conn.prepareStatement(userSql))
            {
                userStmt.setString(1, s.getId());
                userStmt.executeUpdate();
            }
            conn.commit();
            return true;
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return false;
        }
    }


    //删除学生
    public boolean deleteStudent(String id){
        String sql = "delete from student where id = ?";
        String userSql = "delete from user where username = ?";
        try (
                Connection conn = DBUtil.getConnection();
            )
        {
           conn.setAutoCommit(false);
           try(PreparedStatement pstmt = conn.prepareStatement(sql))
           {
               pstmt.setString(1, id);
               pstmt.executeUpdate();
           }
           try(PreparedStatement userStmt = conn.prepareStatement(userSql))
               {
                   userStmt.setString(1, id);
                   int rows = userStmt.executeUpdate();
                   if(rows > 0)
                   {
                       conn.commit();
                       return true;
                   }
                   else{
                       conn.rollback();
                       return false;
                   }
               }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
            return false;
        }
    }

    //修改学生信息
    public boolean updateStudent(Student s){
        String sql = "update student set name = ?, gender = ?, class_name = ? where id = ?";
        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)
            )
            {
                pstmt.setString(1, s.getName());
                pstmt.setString(2, s.getGender());
                pstmt.setString(3, s.getCalssName());
                pstmt.setString(4, s.getId());
                return pstmt.executeUpdate() > 0;
            }
        catch (SQLException e)
            {
                e.printStackTrace();
                return false;
            }
    }

    //查询所有学生
    public List<Student> getAllStudents() {
        List<Student> studs = new ArrayList<>();
        String sql = "select * from student";
        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
                ResultSet rs = pstmt.executeQuery()
            )
        {
            while(rs.next())
            {
                Student s = new Student();
                s.setId(rs.getString("id"));
                s.setName(rs.getString("name"));
                s.setGender(rs.getString("gender"));
                s.setCalssName(rs.getString("class_name"));
                studs.add(s);
            }
        }
        catch (SQLException e)
        {
            e.printStackTrace();
        }
        return studs;
    }

    //按学号查询指定学生
    public Student getStudentById(String id) {
       String sql = "select * from student where id = ?";
       try (
               Connection conn = DBUtil.getConnection();
               PreparedStatement pstmt = conn.prepareStatement(sql)
           )
           {
               pstmt.setString(1, id);
               try (ResultSet rs = pstmt.executeQuery())
               {
                   if(rs.next())
                   {
                       Student s = new Student();
                       s.setId(rs.getString("id"));
                       s.setName(rs.getString("name"));
                       s.setGender(rs.getString("gender"));
                       s.setCalssName(rs.getString("class_name"));
                       return s;
                   }
               }
           }
       catch (SQLException e)
           {
               e.printStackTrace();
           }
           return null;
    }
}
