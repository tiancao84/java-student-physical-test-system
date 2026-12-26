package com.student.physicaltest.network;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.UnknownHostException;
import com.student.physicaltest.commons.Student;

public class ClientNetwork {
    private static final String SERVER_IP = "localhost";
    private static final int SERVER_PORT = 8888;
    // 数据校验规则常量
    private static final int MIN_STUDENT_ID_LENGTH = 6;   // 学号最小长度
    private static final int MAX_STUDENT_ID_LENGTH = 20;  // 学号最大长度
    private static final double MIN_HEIGHT = 1.0;         // 最小身高（米）
    private static final double MAX_HEIGHT = 2.5;         // 最大身高（米）
    private static final double MIN_WEIGHT = 20.0;        // 最小体重（千克）
    private static final double MAX_WEIGHT = 200.0;       // 最大体重（千克）
      public boolean sendStudentToServer(Student student) {
        // 前置数据合法性校验（客户端提前拦截非法数据）
        if (!validateStudentData(student)) {
            System.err.println("!!! 学生数据非法，拒绝发送到服务器！");
            return false;
        }
        // 建立网络连接并发送数据
        try (Socket socket = new Socket(SERVER_IP, SERVER_PORT);
             ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
             ObjectInputStream ois = new ObjectInputStream(socket.getInputStream())) {
            // 发送序列化后的学生对象
            oos.writeObject(student);
            oos.flush(); 
            System.out.println(" 学生数据已发送至服务器，等待响应...");
            // 接收服务器处理结果
            boolean serverResult = ois.readBoolean();
            if (serverResult) {
                System.out.println(" 服务器处理成功：数据已保存/更新");
            } else {
                System.err.println("!!! 服务器处理失败：数据保存/更新出错");
            }
            return serverResult;

        } catch (UnknownHostException e) {
            System.err.println("!!! 网络异常：无法连接到服务器IP(" + SERVER_IP + ")");
            return false;
        } catch (IOException e) {
            System.err.println("!!! 网络通信失败：服务器未启动或端口(" + SERVER_PORT + ")被占用");
            return false;
        } catch (Exception e) {
            System.err.println("!!! 数据发送异常：" + e.getMessage());
            return false;
        }
    }
        // 1. 空值校验
    private boolean validateStudentData(Student student) {
        if (student == null) {
            System.err.println("!!! 校验失败：学生对象为空");
            return false;
        }
        if (student.getStudentId() == null || student.getStudentId().trim().isEmpty()) {
            System.err.println("!!! 校验失败：学号不能为空");
            return false;
        }
        if (student.getName() == null || student.getName().trim().isEmpty()) {
            System.err.println("!!! 校验失败：姓名不能为空");
            return false;
        }
        // 2. 学号格式校验（长度+字符规则）
        String studentId = student.getStudentId().trim();
        if (studentId.length() < MIN_STUDENT_ID_LENGTH || studentId.length() > MAX_STUDENT_ID_LENGTH) {
            System.err.println("!!! 校验失败：学号长度需在" + MIN_STUDENT_ID_LENGTH + "-" + MAX_STUDENT_ID_LENGTH + "位之间");
            return false;
        }
        if (!studentId.matches("[A-Za-z0-9]+")) {
            System.err.println("!!! 校验失败：学号只能包含字母和数字");
            return false;
        }

        // 3. 身高体重范围校验
        double height = student.getHeight();
        if (height < MIN_HEIGHT || height > MAX_HEIGHT) {
            System.err.println("!!! 校验失败：身高需在" + MIN_HEIGHT + "-" + MAX_HEIGHT + "米之间");
            return false;
        }
        double weight = student.getWeight();
        if (weight < MIN_WEIGHT || weight > MAX_WEIGHT) {
            System.err.println("!!! 校验失败：体重需在" + MIN_WEIGHT + "-" + MAX_WEIGHT + "千克之间");
            return false;
        }

        // 所有校验通过
        System.out.println(" 学生数据校验通过，准备发送至服务器...");
        return true;
    }

}