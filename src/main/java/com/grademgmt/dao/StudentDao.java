package com.grademgmt.dao;

import com.grademgmt.entity.Student;
import com.grademgmt.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 学生数据访问层
 */
public class StudentDao {

    /**
     * 按登录账号和密码查询学生，用于登录校验。
     * 账号支持「姓名」或「学号」两种写法，姓名为空串时不会误匹配。
     */
    public Student findByAccountAndPassword(String account, String password) {
        String sql = "SELECT id, student_no, name, gender, class_name, password FROM student "
                + "WHERE (name = ? OR student_no = ?) AND password = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, account);
            ps.setString(2, account);
            ps.setString(3, password);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (Exception e) {
            throw new RuntimeException("查询学生失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return null;
    }

    /**
     * 查询全部学生（成绩录入时下拉选择用）
     */
    public List<Student> findAll() {
        String sql = "SELECT id, student_no, name, gender, class_name, password FROM student ORDER BY student_no";
        List<Student> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (Exception e) {
            throw new RuntimeException("查询学生列表失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return list;
    }

    /**
     * 查询全部班级名称（成绩列表的班级筛选下拉用）
     */
    public List<String> findAllClasses() {
        String sql = "SELECT DISTINCT class_name FROM student WHERE class_name IS NOT NULL ORDER BY class_name";
        List<String> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(rs.getString(1));
            }
        } catch (Exception e) {
            throw new RuntimeException("查询班级列表失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return list;
    }

    private Student mapRow(ResultSet rs) throws Exception {
        Student s = new Student();
        s.setId(rs.getInt("id"));
        s.setStudentNo(rs.getString("student_no"));
        s.setName(rs.getString("name"));
        s.setGender(rs.getString("gender"));
        s.setClassName(rs.getString("class_name"));
        s.setPassword(rs.getString("password"));
        return s;
    }
}
