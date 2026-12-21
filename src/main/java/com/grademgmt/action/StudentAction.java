package com.grademgmt.action;

import com.grademgmt.dao.ScoreDao;
import com.grademgmt.entity.Score;
import com.opensymphony.xwork2.ActionContext;
import com.opensymphony.xwork2.ActionSupport;

import java.util.List;
import java.util.Map;

/**
 * 学生端 Action：查询本人成绩并计算个人统计
 */
public class StudentAction extends ActionSupport {

    private final ScoreDao scoreDao = new ScoreDao();

    private List<Score> scores;
    private double totalScore;
    private double avgScore;
    private int passCount;

    /**
     * 查询当前登录学生的全部成绩
     */
    public String myScores() {
        Map<String, Object> session = ActionContext.getContext().getSession();
        int studentId = (Integer) session.get("userId");
        scores = scoreDao.findByStudentId(studentId);

        totalScore = 0;
        passCount = 0;
        for (Score s : scores) {
            totalScore += s.getScore();
            if (s.isPassed()) {
                passCount++;
            }
        }
        if (!scores.isEmpty()) {
            avgScore = Math.round(totalScore / scores.size() * 10) / 10.0;
        }
        return SUCCESS;
    }

    public List<Score> getScores() {
        return scores;
    }

    public double getTotalScore() {
        return totalScore;
    }

    public double getAvgScore() {
        return avgScore;
    }

    public int getPassCount() {
        return passCount;
    }
}
