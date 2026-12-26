package com.student.physicaltest.client;
import com.student.physicaltest.commons.Student;
import com.student.physicaltest.dao.StudentDAO;
import com.student.physicaltest.network.ClientNetwork;
import com.student.physicaltest.pdf.PDFReportGenerator;
import com.student.physicaltest.statistics.DataAnalyzer;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.Map;
public class ClientGUI {
    // 核心GUI组件
    private JFrame mainFrame;
    private JTextField studentIdField, nameField, heightField, weightField;
    private JTextArea resultArea;
    private JButton saveBtn, queryBtn, reportBtn, clearBtn;
    // 初始化GUI界面
    public void init() {
        // 1. 主窗口配置
        mainFrame = new JFrame("学生体测数据管理系统");
        mainFrame.setSize(700, 500);
        mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        mainFrame.setLocationRelativeTo(null);
        mainFrame.setLayout(new BorderLayout(10, 10));
        mainFrame.getContentPane().setBackground(Color.WHITE);
        // 2. 输入面板
        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 15, 15));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 10, 30));
        inputPanel.setBackground(Color.WHITE);
        inputPanel.add(createLabel("学号（必填）："));
        studentIdField = createTextField();
        inputPanel.add(studentIdField);
        inputPanel.add(createLabel("姓名（必填）："));
        nameField = createTextField();
        inputPanel.add(nameField);
        inputPanel.add(createLabel("身高（m）："));
        heightField = createTextField();
        inputPanel.add(heightField);
        inputPanel.add(createLabel("体重（kg）："));
        weightField = createTextField();
        inputPanel.add(weightField);
        mainFrame.add(inputPanel, BorderLayout.NORTH);
        // 3. 按钮面板
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        btnPanel.setBackground(Color.WHITE);
        // 创建核心按钮
        saveBtn = createButton("保存数据", new Color(33, 150, 243));
        queryBtn = createButton("查询所有", new Color(76, 175, 80));
        reportBtn = createButton("生成PDF", new Color(255, 152, 0));
        clearBtn = createButton("清空输入", new Color(158, 158, 158));
        JButton querySingleBtn = createButton("查询单个", new Color(66, 133, 244));
        JButton deleteBtn = createButton("删除数据", new Color(219, 68, 55));
        // 添加所有按钮
        btnPanel.add(saveBtn);
        btnPanel.add(queryBtn);
        btnPanel.add(reportBtn);
        btnPanel.add(clearBtn);
        btnPanel.add(querySingleBtn);
        btnPanel.add(deleteBtn);
        querySingleBtn.addActionListener(e -> {
            String studentId = studentIdField.getText().trim();
            if (studentId.isEmpty()) {
                resultArea.append(" ! 请输入要查询的学号！\n\n");
                return;
            }
            Student student = new StudentDAO().queryByStudentId(studentId);
            resultArea.append(student != null ? 
                " 查询到数据：\n" + student + "\n\n" : 
                " ! 未找到学号【" + studentId + "】的学生！\n\n");
        });
        deleteBtn.addActionListener(e -> {
            String studentId = studentIdField.getText().trim();
            if (studentId.isEmpty()) {
                resultArea.append("!!! 请输入要删除的学号！\n\n");
                return;
            }
            if (JOptionPane.showConfirmDialog(mainFrame, "确定删除学号【" + studentId + "】的学生数据？", 
                    "确认删除", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                boolean success = new StudentDAO().deleteByStudentId(studentId);
                resultArea.append(success ? 
                    " 学号【" + studentId + "】数据已删除！\n\n" : 
                    "!!! 删除失败（学号不存在或数据库异常）！\n\n");
                if (success) studentIdField.setText("");
            }
        });

        mainFrame.add(btnPanel, BorderLayout.CENTER);

        // 4. 结果面板
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createEmptyBorder(0, 30, 20, 30));
        resultPanel.setBackground(Color.WHITE);
        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("宋体", Font.PLAIN, 12));
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(resultArea);
        scrollPane.setPreferredSize(new Dimension(600, 150));
        resultPanel.add(new JLabel("操作日志："), BorderLayout.NORTH);
        resultPanel.add(scrollPane, BorderLayout.CENTER);
        mainFrame.add(resultPanel, BorderLayout.SOUTH);
        // 5. 绑定核心按钮事件
        bindButtonEvents();
        // 6. 显示窗口
        mainFrame.setVisible(true);
    }
    // 辅助方法
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("宋体", Font.PLAIN, 14));
        return label;
    }
    private JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("宋体", Font.PLAIN, 14));
        return tf;
    }
    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("宋体", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setPreferredSize(new Dimension(120, 30));
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        return btn;
    }
    // 绑定按钮事件
    private void bindButtonEvents() {
        // 保存数据
        saveBtn.addActionListener(e -> {
            try {
                String sid = studentIdField.getText().trim();
                String name = nameField.getText().trim();
                double h = Double.parseDouble(heightField.getText().trim());
                double w = Double.parseDouble(weightField.getText().trim());

                if (sid.isEmpty() || name.isEmpty()) {
                    resultArea.append("!!! 学号和姓名不能为空！\n\n");
                    return;
                }

                Student s = new Student(sid, name, h, w);
                resultArea.append("数据验证通过：" + s + "\n");

                boolean localOk = new StudentDAO().save(s);
                boolean serverOk = new ClientNetwork().sendStudentToServer(s);

                if (localOk && serverOk) {
                    resultArea.append("本地和服务器保存成功！\n\n");
                } else if (localOk) {
                    resultArea.append("! 本地保存成功，服务器保存失败（可能未启动）！\n\n");
                } else {
                    resultArea.append("!!! 保存失败，请检查数据库！\n\n");
                }
            } catch (NumberFormatException ex) {
                resultArea.append("!!! 身高/体重必须输入数字！\n\n");
            } catch (Exception ex) {
                resultArea.append("!!! 保存异常：" + ex.getMessage() + "\n\n");
            }
        });

        // 查询所有
        queryBtn.addActionListener(e -> {
            try {
                List<Student> list = new StudentDAO().queryAll();
                if (list.isEmpty()) {
                    resultArea.append("! 数据库暂无学生数据！\n\n");
                    return;
                }
                resultArea.append("查询到 " + list.size() + " 条数据：\n");
                for (Student s : list) resultArea.append(s + "\n");
                resultArea.append("\n");
            } catch (Exception ex) {
                resultArea.append("!!! 查询异常：" + ex.getMessage() + "\n\n");
            }
        });

        // 生成PDF
        reportBtn.addActionListener(e -> {
            try {
                StudentDAO dao = new StudentDAO();
                List<Student> list = dao.queryAll();
                if (list.isEmpty()) {
                    resultArea.append("!!! 无数据，无法生成PDF！\n\n");
                    return;
                }

                DataAnalyzer da = new DataAnalyzer(dao);
                String path = "学生体测报告_" + System.currentTimeMillis() + ".pdf";
                new PDFReportGenerator().generateReport(list, da.getBMIDistribution(), 
                        da.getQualifiedRate(), path);
                resultArea.append("PDF生成成功：" + path + "\n\n");
            } catch (Exception ex) {
                resultArea.append("!!! 生成PDF异常：" + ex.getMessage() + "\n\n");
            }
        });

        // 清空输入
        clearBtn.addActionListener(e -> {
            studentIdField.setText("");
            nameField.setText("");
            heightField.setText("");
            weightField.setText("");
            resultArea.append("输入已清空！\n\n");
        });
    }
}