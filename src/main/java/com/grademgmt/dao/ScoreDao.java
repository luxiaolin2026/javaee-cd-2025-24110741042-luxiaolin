package com.grademgmt.dao;

import com.grademgmt.entity.CourseStat;
import com.grademgmt.entity.Score;
import com.grademgmt.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * 成绩数据访问层：成绩的增删改查与统计计算
 */
public class ScoreDao {

    private static final String BASE_SELECT =
            "SELECT s.id, s.student_id, s.course_id, s.teacher_id, s.score, s.updated_at, "
            + "st.student_no, st.name AS student_name, st.class_name, "
            + "c.course_name, IFNULL(t.name, '-') AS teacher_name "
            + "FROM score s "
            + "JOIN student st ON s.student_id = st.id "
            + "JOIN course c ON s.course_id = c.id "
            + "LEFT JOIN teacher t ON s.teacher_id = t.id ";

    /** 默认排序：按课程、再按学号 */
    private static final String ORDER_DEFAULT = "c.id, st.student_no";

    /** 允许前端传入的排序字段白名单，避免 SQL 拼接被注入 */
    private static String sortColumn(String sort) {
        if (sort == null) {
            return null;
        }
        switch (sort) {
            case "studentNo":
                return "st.student_no";
            case "studentName":
                return "st.name";
            case "className":
                return "st.class_name";
            case "courseName":
                return "c.course_name";
            case "score":
                return "s.score";
            case "updatedAt":
                return "s.updated_at";
            default:
                return null;
        }
    }

    /** 拼接筛选条件，参数按顺序放入 params */
    private static String buildWhere(int courseId, String keyword, String className, List<Object> params) {
        StringBuilder where = new StringBuilder("WHERE 1 = 1 ");
        if (courseId > 0) {
            where.append("AND s.course_id = ? ");
            params.add(courseId);
        }
        if (className != null && !className.trim().isEmpty()) {
            where.append("AND st.class_name = ? ");
            params.add(className.trim());
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            where.append("AND (st.student_no LIKE ? OR st.name LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        return where.toString();
    }

    /**
     * 统计符合条件的成绩条数（分页用）
     */
    public int count(int courseId, String keyword, String className) {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT COUNT(*) FROM score s "
                + "JOIN student st ON s.student_id = st.id "
                + "JOIN course c ON s.course_id = c.id "
                + buildWhere(courseId, keyword, className, params);

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        } catch (Exception e) {
            throw new RuntimeException("统计成绩条数失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 汇总当前筛选结果：返回 [平均分, 及格率]，无数据时返回 [0, 0]
     */
    public double[] summary(int courseId, String keyword, String className) {
        List<Object> params = new ArrayList<>();
        String sql = "SELECT IFNULL(ROUND(AVG(s.score), 1), 0) AS avg_score, "
                + "SUM(CASE WHEN s.score >= 60 THEN 1 ELSE 0 END) AS pass_cnt "
                + "FROM score s "
                + "JOIN student st ON s.student_id = st.id "
                + "JOIN course c ON s.course_id = c.id "
                + buildWhere(courseId, keyword, className, params);

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            rs = ps.executeQuery();
            if (rs.next()) {
                double avg = rs.getDouble("avg_score");
                int pass = rs.getInt("pass_cnt");
                int total = count(courseId, keyword, className);
                double rate = total == 0 ? 0.0 : Math.round(pass * 1000.0 / total) / 10.0;
                return new double[]{avg, rate};
            }
        } catch (Exception e) {
            throw new RuntimeException("汇总成绩失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return new double[]{0, 0};
    }

    /**
     * 分页 + 排序查询成绩列表
     *
     * @param courseId 课程ID，0 表示全部
     * @param keyword  学号或姓名关键字，可为空
     * @param sort     排序字段，不在白名单内则用默认排序
     * @param dir      asc / desc
     * @param offset   起始行
     * @param limit    每页条数
     */
    public List<Score> findPage(int courseId, String keyword, String className, String sort, String dir, int offset, int limit) {
        List<Object> params = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        sql.append(buildWhere(courseId, keyword, className, params));

        String column = sortColumn(sort);
        if (column == null) {
            sql.append("ORDER BY ").append(ORDER_DEFAULT);
        } else {
            sql.append("ORDER BY ").append(column)
                    .append("desc".equalsIgnoreCase(dir) ? " DESC" : " ASC")
                    .append(", ").append(ORDER_DEFAULT);
        }
        sql.append(" LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        List<Score> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (Exception e) {
            throw new RuntimeException("查询成绩列表失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return list;
    }

    /**
     * 按主键查询单条成绩（编辑时回显）
     */
    public Score findById(int id) {
        String sql = BASE_SELECT + "WHERE s.id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (Exception e) {
            throw new RuntimeException("查询成绩详情失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return null;
    }

    /**
     * 查询某学生的全部成绩（学生端使用）
     */
    public List<Score> findByStudentId(int studentId) {
        String sql = BASE_SELECT + "WHERE s.student_id = ? ORDER BY c.id";
        List<Score> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (Exception e) {
            throw new RuntimeException("查询学生成绩失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return list;
    }

    /**
     * 判断某学生某课程是否已有成绩，返回成绩记录ID，没有则返回 0
     */
    public int findIdByStudentAndCourse(int studentId, int courseId) {
        String sql = "SELECT id FROM score WHERE student_id = ? AND course_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
        } catch (Exception e) {
            throw new RuntimeException("查询成绩是否存在失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return 0;
    }

    /**
     * 新增成绩
     */
    public void insert(Score s) {
        String sql = "INSERT INTO score (student_id, course_id, teacher_id, score) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, s.getStudentId());
            ps.setInt(2, s.getCourseId());
            ps.setInt(3, s.getTeacherId());
            ps.setDouble(4, s.getScore());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("新增成绩失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 修改成绩
     */
    public void update(Score s) {
        String sql = "UPDATE score SET student_id = ?, course_id = ?, score = ?, teacher_id = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, s.getStudentId());
            ps.setInt(2, s.getCourseId());
            ps.setDouble(3, s.getScore());
            ps.setInt(4, s.getTeacherId());
            ps.setInt(5, s.getId());
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("修改成绩失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 删除成绩
     */
    public void delete(int id) {
        String sql = "DELETE FROM score WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException("删除成绩失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 按课程统计：人数、平均分、最高分、最低分、及格人数、及格率
     */
    public List<CourseStat> statistics() {
        String sql = "SELECT c.course_name, COUNT(*) AS cnt, "
                + "ROUND(AVG(s.score), 1) AS avg_score, "
                + "MAX(s.score) AS max_score, "
                + "MIN(s.score) AS min_score, "
                + "SUM(CASE WHEN s.score >= 60 THEN 1 ELSE 0 END) AS pass_cnt "
                + "FROM score s JOIN course c ON s.course_id = c.id "
                + "GROUP BY c.id, c.course_name ORDER BY c.id";

        List<CourseStat> list = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                CourseStat cs = new CourseStat();
                cs.setCourseName(rs.getString("course_name"));
                cs.setCount(rs.getInt("cnt"));
                cs.setAvgScore(rs.getDouble("avg_score"));
                cs.setMaxScore(rs.getDouble("max_score"));
                cs.setMinScore(rs.getDouble("min_score"));
                cs.setPassCount(rs.getInt("pass_cnt"));
                int cnt = cs.getCount();
                cs.setPassRate(cnt == 0 ? 0.0 : Math.round(cs.getPassCount() * 1000.0 / cnt) / 10.0);
                list.add(cs);
            }
        } catch (Exception e) {
            throw new RuntimeException("统计成绩失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
        return list;
    }

    private Score mapRow(ResultSet rs) throws Exception {
        Score s = new Score();
        s.setId(rs.getInt("id"));
        s.setStudentId(rs.getInt("student_id"));
        s.setCourseId(rs.getInt("course_id"));
        s.setTeacherId(rs.getInt("teacher_id"));
        s.setScore(rs.getDouble("score"));
        s.setStudentNo(rs.getString("student_no"));
        s.setStudentName(rs.getString("student_name"));
        s.setClassName(rs.getString("class_name"));
        s.setCourseName(rs.getString("course_name"));
        s.setTeacherName(rs.getString("teacher_name"));
        s.setUpdatedAt(rs.getString("updated_at"));
        return s;
    }
}
