package com.student.service;

import com.student.model.User;
import com.student.util.DBUtil;

import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.Connection;
import java.sql.ResultSet;

public class UserService {
    public User login(String username,String password)
    {
        String sql = "select * from user where username = ? and password = ?";
        try (
                Connection conn = DBUtil.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql);
        ) {
            pstmt.setString(1, username);
            pstmt.setString(2,password);
            try(
                    ResultSet rs = pstmt.executeQuery();
                    ){
                if(rs.next())
                {
                    User u = new User();
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("password"));
                    u.setRole(rs.getString("role"));
                    return u;
                }
            }
        }catch(SQLException e){
            e.printStackTrace();
        }
        return null;
    }

}
