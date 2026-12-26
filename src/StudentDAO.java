package com.student.physicaltest.dao;
import com.student.physicaltest.commons.DBUtil;
import com.student.physicaltest.commons.Student;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    public boolean save(Student student) {
        String sql = "INSERT INTO student (student_id, name, height, weight, bmi, is_qualified) " +
                "VALUES (?, ?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "name=?, height=?, weight=?, bmi=?, is_qualified=?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, student.getStudentId());
            pstmt.setString(2, student.getName());
            pstmt.setDouble(3, student.getHeight());
            pstmt.setDouble(4, student.getWeight());
            pstmt.setDouble(5, student.getBmi());
            pstmt.setBoolean(6, student.isQualified());
            pstmt.setString(7, student.getName());
            pstmt.setDouble(8, student.getHeight());
            pstmt.setDouble(9, student.getWeight());
            pstmt.setDouble(10, student.getBmi());
            pstmt.setBoolean(11, student.isQualified());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("!!! 保存学生数据失败：" + e.getMessage());
            return false;
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }
    // 查询所有学生数据
    public List<Student> queryAll() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM student ORDER BY student_id ASC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            rs = pstmt.executeQuery();
            while (rs.next()) {
                Student student = new Student(
                    rs.getString("student_id"),
                    rs.getString("name"),
                    rs.getDouble("height"),
                    rs.getDouble("weight")
                );
                students.add(student);
            }
        } catch (SQLException e) {
            System.err.println("!!! 查询学生数据失败：" + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return students;
    }
    // 按学号查询单个学生
    public Student queryByStudentId(String studentId) {
        String sql = "SELECT * FROM student WHERE student_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, studentId);
            rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Student(
                    rs.getString("student_id"),
                    rs.getString("name"),
                    rs.getDouble("height"),
                    rs.getDouble("weight")
                );
            }
        } catch (SQLException e) {
            System.err.println("!!! 按学号查询失败：" + e.getMessage());
        } finally {
            DBUtil.close(conn, pstmt, rs);
        }
        return null;
    }
    // 按学号删除学生数据
    public boolean deleteByStudentId(String studentId) {
        String sql = "DELETE FROM student WHERE student_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DBUtil.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, studentId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("!!! 删除学生数据失败：" + e.getMessage());
            return false;
        } finally {
            DBUtil.close(conn, pstmt);
        }
    }
}