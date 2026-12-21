package com.grademgmt.dao;

import com.grademgmt.entity.Teacher;
import com.grademgmt.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * 教师数据访问层
 */
public class TeacherDao {

    /**
     * 按工号和密码查询教师，用于登录校验
     */
    public Teacher findByNoAndPassword(String teacherNo, String password) {
        String sql = "SELECT id, teacher_no, name, password FROM teacher WHERE teacher_no = ? AND password = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, teacherNo);
            ps.setString(2, password);
            rs = ps.executeQuery();
            if (rs.next()) {
                Teacher t = new Teacher();
                t.setId(rs.getInt("id"));
                t.setTeacherNo(rs.getString("teacher_no"));
                t.setName(rs.getString("name"));
                t.setPassword(rs.getString("password"));
                return t;
            }
        } catch (Exception e) {
            throw new RuntimeException("查询教师失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return null;
    }
}
