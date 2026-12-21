package com.grademgmt.dao;

import com.grademgmt.entity.Course;
import com.grademgmt.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 课程数据访问层
 */
public class CourseDao {

    /**
     * 查询全部课程（用于筛选条件与录入表单的下拉列表）
     */
    public List<Course> findAll() {
        String sql = "SELECT id, course_name FROM course ORDER BY id";
        List<Course> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Course c = new Course();
                c.setId(rs.getInt("id"));
                c.setCourseName(rs.getString("course_name"));
                list.add(c);
            }
        } catch (Exception e) {
            throw new RuntimeException("查询课程失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return list;
    }
}
