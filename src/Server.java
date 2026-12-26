package com.student.physicaltest.server;
import com.student.physicaltest.commons.Student;
import com.student.physicaltest.dao.StudentDAO;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
public class Server {
    private static final int PORT = 8888; 
    private ServerSocket serverSocket; 
    private ExecutorService threadPool; 
    private StudentDAO studentDAO; 
    // 构造方法：初始化线程池和DAO
    public Server() {
        this.studentDAO = new StudentDAO();
         this.threadPool = Executors.newFixedThreadPool(20);
    }
    // 启动服务器
    public void start() {
        try {
            // 1. 创建ServerSocket，监听指定端口
            serverSocket = new ServerSocket(PORT);
            System.out.println("======================================");
            System.out.println(" 体测系统服务器已启动");
            System.out.println(" 监听端口：" + PORT);
            System.out.println(" 线程池大小：20（支持20个并发客户端）");
            System.out.println("======================================");

            // 2. 循环接收客户端连接（死循环，一直运行）
            while (!serverSocket.isClosed()) {
                Socket clientSocket = serverSocket.accept(); 
                System.out.println("\n 新客户端连接：" + clientSocket.getInetAddress());
                threadPool.submit(new ClientHandler(clientSocket));
            }

        } catch (IOException e) {
            System.err.println("!!! 服务器启动失败：" + e.getMessage());
            stop(); // 启动失败时关闭服务器
        }
    }
    // 关闭服务器（释放资源）
    public void stop() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            threadPool.shutdown(); // 关闭线程池
            System.out.println("!!! 服务器已关闭");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 内部类：客户端处理器（每个客户端一个实例，由线程池管理）
    private class ClientHandler implements Runnable {
        private Socket clientSocket;

        public ClientHandler(Socket clientSocket) {
            this.clientSocket = clientSocket;
        }

        @Override
        public void run() {
            // try-with-resources：自动关闭流和Socket
            try (ObjectInputStream ois = new ObjectInputStream(clientSocket.getInputStream());
                 ObjectOutputStream oos = new ObjectOutputStream(clientSocket.getOutputStream())) {

                Object obj = ois.readObject();
                if (obj instanceof Student) {
                    Student student = (Student) obj;
                    System.out.println(" 收到客户端数据（保存/更新）：" + student);
                    boolean saveSuccess = studentDAO.save(student);
                    oos.writeBoolean(saveSuccess);
                    System.out.println(" 保存/更新处理完成：" + (saveSuccess ? "成功" : "失败"));
                } else if (obj instanceof String) {
                    // 处理查询/删除指令
                    String cmd = (String) obj;
                    System.out.println(" 收到客户端指令：" + cmd);
                    if (cmd.startsWith("QUERY_")) {
                        String studentId = cmd.substring(6);
                        Student student = studentDAO.queryByStudentId(studentId);
                        oos.writeObject(student); // 向客户端返回查询结果
                        System.out.println(" 查询指令处理完成：学号【" + studentId + "】" + (student != null ? "找到数据" : "无数据"));
                    } else if (cmd.startsWith("DELETE_")) {
                        String studentId = cmd.substring(7);
                        boolean delSuccess = studentDAO.deleteByStudentId(studentId);
                        oos.writeBoolean(delSuccess); // 向客户端返回删除结果
                        System.out.println(" 删除指令处理完成：学号【" + studentId + "】" + (delSuccess ? "删除成功" : "删除失败"));
                    } else {
                        // 未知指令处理
                        System.err.println("! 收到未知指令：" + cmd);
                        oos.writeBoolean(false); // 返回失败标识
                    }
                } else {
                    // 非Student/非String类型数据，返回失败
                    System.err.println("!!!  收到不支持的数据类型：" + obj.getClass().getName());
                    oos.writeBoolean(false);
                }

            } catch (IOException | ClassNotFoundException e) {
                System.err.println("!!! 客户端处理失败：" + e.getMessage());
            } finally {
                // 关闭客户端Socket
                try {
                    clientSocket.close();
                    System.out.println(" 客户端连接已关闭");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    // 服务器主方法（单独启动服务器时使用）
    public static void main(String[] args) {
        new Server().start();
    }
}