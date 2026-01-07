package prev.sympsel.ui;

import prev.sympsel.dadabase.DatabaseManager;
import prev.sympsel.entity.ConstValue;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class InputWindows extends JDialog {
    private final JTextArea sqlTextArea;

    public InputWindows(JFrame parent) {
        super(parent, "精细化查询--请输入MySQL代码", true);
        setSize(600, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // 初始化输入框
        sqlTextArea = new JTextArea();
        sqlTextArea.setFont(new Font("JetBrain Momo", Font.PLAIN, 14));
        sqlTextArea.setLineWrap(true); // 自动换行
        JScrollPane scrollPane = new JScrollPane(sqlTextArea);
        add(scrollPane, BorderLayout.CENTER);

        // 初始化按钮面板
        JPanel buttonPanel = new JPanel();
        JButton executeButton = new JButton("执行查询");
        JButton cancelButton = new JButton("取消");

        buttonPanel.add(executeButton);
        buttonPanel.add(cancelButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // 添加按钮事件监听
        executeButton.addActionListener(_ -> {
            String sql = sqlTextArea.getText().trim();
            if (sql.isEmpty()) {
                JOptionPane.showMessageDialog(InputWindows.this,
                        "请输入有效的SQL查询语句！", "错误", JOptionPane.ERROR_MESSAGE);
            } else {
                dispose(); // 关闭当前窗口
                executeSQL(sql, parent);
            }
        });

        cancelButton.addActionListener(_ -> {
            dispose();
            parent.setVisible(true);
        });

        // 获取表结构信息并设置为输入框的默认内容
        String defaultSQL = getTableStructure();
        defaultSQL = defaultSQL + String.format("""
                -- 默认查询语句（仅支持全列查询，根据需求进行条件查询）
                select id, title, price, count from %s;
                """, ConstValue.BOOKS_TABLE);
        sqlTextArea.setText(defaultSQL);

        // 确保窗口可见
        setVisible(true);
    }

    private void executeSQL(String sql, JFrame parent) {
        // 调用查询逻辑并显示结果
        new ResultSetView(sql, parent);
        parent.setVisible(false);
    }

    private String getTableStructure() {
        StringBuilder structureInfo = new StringBuilder();
        structureInfo.append("-- 表结构信息（").append(ConstValue.BOOKS_TABLE).append(" 表）\n");

        try {
            Connection connection = DatabaseManager.getConnection();
            String sql = String.format("DESCRIBE %s", ConstValue.BOOKS_TABLE);
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                String fieldName = resultSet.getString("Field");
                String fieldType = resultSet.getString("Type");
                String fieldNull = resultSet.getString("Null");
                String fieldKey = resultSet.getString("Key");
                String fieldDefault = resultSet.getString("Default");
                String fieldExtra = resultSet.getString("Extra");

                structureInfo.append(String.format("-- %s\t%s\t%s\t%s\t%s\t%s\n",
                        fieldName, fieldType, fieldNull, fieldKey, fieldDefault, fieldExtra));
            }
        } catch (SQLException e) {
            structureInfo.append("-- 无法获取表结构信息：").append(e.getMessage()).append("\n");
        }

        return structureInfo.toString();
    }
}