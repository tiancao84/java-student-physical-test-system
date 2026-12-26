
package com.student.physicaltest.statistics;
import com.student.physicaltest.commons.Student;
import com.student.physicaltest.dao.StudentDAO;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataAnalyzer {
    private StudentDAO studentDAO;
    public DataAnalyzer(StudentDAO studentDAO) {
        this.studentDAO = studentDAO;
    }
    // 统计BMI分布（偏瘦/正常/超重/肥胖的人数）【原有功能保留】
    public Map<String, Integer> getBMIDistribution() {
        Map<String, Integer> distribution = new HashMap<>();
        // 初始化4个分类
        distribution.put("偏瘦", 0);
        distribution.put("正常", 0);
        distribution.put("超重", 0);
        distribution.put("肥胖", 0);
        List<Student> students = studentDAO.queryAll();
        for (Student student : students) {
            String category = student.getBMICategory();
            distribution.put(category, distribution.get(category) + 1);
        }
        return distribution;
    }
    
    // 计算体测达标率（保留2位小数）
    public double getQualifiedRate() {
        List<Student> students = studentDAO.queryAll();
        if (students.isEmpty()) return 0.0; 
        long qualifiedCount = students.stream().filter(Student::isQualified).count();
        return Math.round((qualifiedCount * 100.0 / students.size()) * 100) / 100.0;
    }
    // 计算所有学生BMI平均值（保留2位小数）
    public double getAverageBMI() {
        List<Student> students = studentDAO.queryAll();
        if (students.isEmpty()) return 0.0;
                double totalBMI = 0.0;
        for (Student student : students) {
            totalBMI += student.getBmi();
        }
        // 计算平均值并四舍五入保留2位小数
        double average = totalBMI / students.size();
        return Math.round(average * 100) / 100.0;
    }
    // 统计BMI各分类占比（保留2位小数）
    public Map<String, Double> getBMICategoryRatio() {
        Map<String, Double> ratioMap = new HashMap<>();
        List<Student> students = studentDAO.queryAll();
                if (students.isEmpty()) {
            ratioMap.put("偏瘦", 0.0);
            ratioMap.put("正常", 0.0);
            ratioMap.put("超重", 0.0);
            ratioMap.put("肥胖", 0.0);
            return ratioMap;
        }
        // 先获取人数分布，再计算占比
        Map<String, Integer> distribution = getBMIDistribution();
        int total = students.size();
                for (Map.Entry<String, Integer> entry : distribution.entrySet()) {
            double ratio = (entry.getValue() * 100.0 / total);
            ratioMap.put(entry.getKey(), Math.round(ratio * 100) / 100.0);
        }
        return ratioMap;
    }
}