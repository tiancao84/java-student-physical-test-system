package com.student.physicaltest.commons;
import java.io.Serializable;
public class Student implements Serializable {
	private static final long serialVersionUID = 165294914628138524L;
	private String studentId; 
    private String name;       
    private double height;     
    private double weight;    
    private double bmi;        
    private boolean isQualified; 
    public Student(String studentId, String name, double height, double weight) {
        if (studentId == null || studentId.trim().isEmpty())
            throw new IllegalArgumentException("学号不能为空");
        if (name == null || name.trim().isEmpty())
            throw new IllegalArgumentException("姓名不能为空");
        if (height < 0.5 || height > 2.5)
            throw new IllegalArgumentException("身高范围：0.5-2.5m");
        if (weight < 10 || weight > 200)
            throw new IllegalArgumentException("体重范围：10-200kg");
        this.studentId = studentId.trim();
        this.name = name.trim();
        this.height = Math.round(height * 100) / 100.0;
        this.weight = Math.round(weight * 100) / 100.0;
        this.bmi = calculateBMI();
        this.isQualified = bmi >= 18.5 && bmi <= 23.9;
    }
    
    public Student() {
		// TODO Auto-generated constructor stub
    	this.studentId="默认学号";
    	this.name="默认姓名";
    	this.height=0.0;
    	this.weight=0.0;
	}
	// 计算BMI
    private double calculateBMI() {
        return Math.round((weight / (height * height)) * 100) / 100.0;
    }
    // Getter方法
    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public double getHeight() { return height; }
    public double getWeight() { return weight; }
    public double getBmi() { return bmi; }
    public boolean isQualified() { return isQualified; }
    // BMI等级描述
    public String getBMICategory() {
        return bmi < 18.5 ? "偏瘦" : (bmi <= 23.9 ? "正常" :
        	(bmi <= 27.9 ? "超重" : "肥胖"));
    }
    @Override
    public String toString() {
        return String.format("学号：%s | 姓名：%s | 身高：%.2fm | "
        		+ "体重：%.2fkg | BMI：%.2f | %s | %s",
                studentId, name, height, weight, bmi, 
                getBMICategory(), isQualified ? "达标" : "未达标");
    }
}