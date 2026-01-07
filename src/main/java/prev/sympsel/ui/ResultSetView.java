package prev.sympsel.ui;

import prev.sympsel.dadabase.DatabaseManager;
import prev.sympsel.entity.Book;
import prev.sympsel.util.View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.List;

public class ResultSetView extends SuperView {
    public ResultSetView(String sql, JFrame parent) {
        super();
        setTitle("查询结果");

        List<Book> books = new ArrayList<>();
        Map<String, Long> bookCounts = new HashMap<>();

        try {
            Connection connection = DatabaseManager.getConnection();
            Scanner scanner = new Scanner(sql);
            if (sql.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "请输入有效的SQL查询语句！\n", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // 跳过注释行，找到第一个非注释行
            while (scanner.hasNextLine()) {
                String line = scanner.nextLine().trim();
                if (line.startsWith("--") || line.isEmpty()) {
                    continue; // 跳过注释行和空行
                }

                // 将找到的有效行重新放入新的scanner
                Scanner lineScanner = new Scanner(line);
                if (lineScanner.hasNext()) {
                    String operation = lineScanner.next().toLowerCase();
                    if ("select".equals(operation)) {
                        break;
                    } else {
                        JOptionPane.showMessageDialog(this, "请输入有效的SQL查询语句！\n" +
                                "并且你只有全列select权限", "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                lineScanner.close();
            }
            scanner.close();
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                String id = resultSet.getString("id");
                String title = resultSet.getString("title");
                double price = resultSet.getDouble("price");
                long count = resultSet.getLong("count");

                Book book = new Book(id, title, price);
                books.add(book);
                bookCounts.put(id, count);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "查询失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 显示表格视图
        data = View.initData(books, bookCounts);
        jTable = View.initTable(tableModel);
        View.updateTable(books, bookCounts, tableModel, jTable);
        JScrollPane jScrollPane = new JScrollPane(jTable);
        add(jScrollPane, BorderLayout.CENTER);
        setVisible(true);

        // 设置为模态
        setAlwaysOnTop(true);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                parent.setVisible(true);
            }
        });
    }
    public ResultSetView(List<Book> books, Map<String, Long> bookCounts, JFrame parent) {
        super();
        // 显示表格视图
        data = View.initData(books, bookCounts);
        jTable = View.initTable(tableModel);

        View.updateTable(books, bookCounts, tableModel, jTable);

        JScrollPane jScrollPane = new JScrollPane(jTable);
        add(jScrollPane, BorderLayout.CENTER);
        setVisible(true);
        View.updateTable(books, bookCounts, tableModel, jTable);
        // 设置为模态
        setAlwaysOnTop(true);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                parent.setVisible(true);
            }
        });
    }
}
