package com.grademgmt.action;

import com.grademgmt.dao.CourseDao;
import com.grademgmt.dao.ScoreDao;
import com.grademgmt.dao.StudentDao;
import com.grademgmt.entity.Course;
import com.grademgmt.entity.CourseStat;
import com.grademgmt.entity.Score;
import com.grademgmt.entity.Student;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;
import com.opensymphony.xwork2.Preparable;

import java.util.List;
import java.util.Map;

/**
 * 教师端成绩管理 Action：列表、录入、修改、删除、统计
 */
public class ScoreAction extends ActionSupport implements Preparable {

    private final ScoreDao scoreDao = new ScoreDao();
    private final StudentDao studentDao = new StudentDao();
    private final CourseDao courseDao = new CourseDao();

    // ---- 表单参数 ----
    /** 成绩记录ID，0 表示新增 */
    private int id;
    private int studentId;
    private int courseId;
    private double scoreValue;
    /** 列表筛选：课程ID，0 表示全部 */
    private int filterCourseId;
    /** 列表筛选：学号或姓名关键字 */
    private String keyword;
    /** 列表筛选：班级名称，空表示全部 */
    private String className;
    /** 分页：当前页码，从 1 开始 */
    private int page = 1;
    /** 分页：每页条数，只允许 10 / 20 */
    private int size = 10;
    /** 排序字段与方向 */
    private String sort;
    private String dir;

    // ---- 页面数据 ----
    private List<Score> scores;
    private List<Student> students;
    private List<Course> courses;
    private List<CourseStat> stats;
    /** 班级筛选下拉数据 */
    private List<String> classes;
    /** 分页统计 */
    private int total;
    private int totalPages = 1;
    /** 当前筛选结果的汇总：平均分、及格率 */
    private double avgScore;
    private double passRate;

    /**
     * 无公共准备工作
     */
    @Override
    public void prepare() {
    }

    /**
     * 进入新增 / 修改页面前加载学生、课程下拉数据
     */
    public void prepareToAdd() {
        loadOptions();
    }

    /**
     * 保存前加载下拉数据，保证校验失败回显表单时下拉框仍然完整
     */
    public void prepareSave() {
        loadOptions();
    }

    private void loadOptions() {
        students = studentDao.findAll();
        courses = courseDao.findAll();
    }

    /**
     * 成绩列表（课程筛选 + 关键字搜索 + 分页 + 排序）
     */
    public String list() {
        if (size != 10 && size != 20) {
            size = 10;
        }
        total = scoreDao.count(filterCourseId, keyword, className);
        totalPages = total == 0 ? 1 : (total + size - 1) / size;
        if (page < 1) {
            page = 1;
        }
        if (page > totalPages) {
            page = totalPages;
        }

        scores = scoreDao.findPage(filterCourseId, keyword, className, sort, dir, (page - 1) * size, size);
        courses = courseDao.findAll();
        classes = studentDao.findAllClasses();
        double[] sum = scoreDao.summary(filterCourseId, keyword, className);
        avgScore = sum[0];
        passRate = sum[1];
        return SUCCESS;
    }

    /**
     * 跳转到录入 / 修改页面
     */
    public String toAdd() {
        if (id > 0) {
            Score s = scoreDao.findById(id);
            if (s == null) {
                addActionError("要修改的成绩记录不存在");
                return INPUT;
            }
            this.studentId = s.getStudentId();
            this.courseId = s.getCourseId();
            this.scoreValue = s.getScore();
        }
        return SUCCESS;
    }

    /**
     * 保存成绩：id>0 为修改；否则新增（同一学生同一课程已存在时改为更新）
     */
    public String save() {
        if (studentId <= 0) {
            addActionError("请选择学生");
        }
        if (courseId <= 0) {
            addActionError("请选择课程");
        }
        if (scoreValue < 0 || scoreValue > 100) {
            addActionError("分数必须在 0 ~ 100 之间");
        }
        if (hasErrors()) {
            return INPUT;
        }

        int existId = scoreDao.findIdByStudentAndCourse(studentId, courseId);
        if (id > 0 && existId > 0 && existId != id) {
            addActionError("该学生已存在该课程的成绩，请直接编辑那条记录，不要重复添加");
            return INPUT;
        }

        Map<String, Object> session = ActionContext.getContext().getSession();
        int teacherId = (Integer) session.get("userId");

        Score s = new Score();
        s.setStudentId(studentId);
        s.setCourseId(courseId);
        s.setScore(scoreValue);
        s.setTeacherId(teacherId);

        if (id > 0) {
            s.setId(id);
            scoreDao.update(s);
        } else if (existId > 0) {
            s.setId(existId);
            scoreDao.update(s);
        } else {
            scoreDao.insert(s);
        }
        addActionMessage("成绩保存成功");
        return SUCCESS;
    }

    /**
     * 删除成绩
     */
    public String delete() {
        if (id > 0) {
            scoreDao.delete(id);
            addActionMessage("成绩已删除");
        }
        return SUCCESS;
    }

    /**
     * 统计：各课程平均分、及格率
     */
    public String stats() {
        stats = scoreDao.statistics();
        return SUCCESS;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public double getScoreValue() {
        return scoreValue;
    }

    public void setScoreValue(double scoreValue) {
        this.scoreValue = scoreValue;
    }

    public int getFilterCourseId() {
        return filterCourseId;
    }

    public void setFilterCourseId(int filterCourseId) {
        this.filterCourseId = filterCourseId;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    public String getDir() {
        return dir;
    }

    public void setDir(String dir) {
        this.dir = dir;
    }

    public int getTotal() {
        return total;
    }

    public int getTotalPages() {
        return totalPages;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public List<String> getClasses() {
        return classes;
    }

    public double getAvgScore() {
        return avgScore;
    }

    public double getPassRate() {
        return passRate;
    }

    public List<Score> getScores() {
        return scores;
    }

    public List<Student> getStudents() {
        return students;
    }

    public List<Course> getCourses() {
        return courses;
    }

    public List<CourseStat> getStats() {
        return stats;
    }
}
