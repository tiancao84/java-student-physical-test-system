package com.student.physicaltest;

import com.student.physicaltest.client.ClientGUI;
import com.student.physicaltest.server.Server;

import javax.swing.SwingUtilities;

// 主程序入口（一键启动服务器和客户端GUI）
public class Main {
    public static void main(String[] args) {
        // 1. 启动服务器（独立线程，避免阻塞GUI）
        new Thread(() -> {
            Server server = new Server();
            server.start();
        }).start();

        // 2. 启动客户端GUI（Swing线程安全：使用SwingUtilities.invokeLater）
        SwingUtilities.invokeLater(() -> {
            ClientGUI clientGUI = new ClientGUI();
            clientGUI.init();
        });
    }
}