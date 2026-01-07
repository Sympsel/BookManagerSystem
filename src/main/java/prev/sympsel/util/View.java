package prev.sympsel.util;

import prev.sympsel.entity.Book;
import prev.sympsel.entity.BookManageSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;
import java.util.Map;

public class View extends JFrame {

    // 表格头样式
    public static void setTableHeaderStyle(JTable jTable) {
        JTableHeader header = jTable.getTableHeader();
        header.setFont(new Font("微软雅黑", Font.BOLD, 15));
        header.setBackground(new Color(120, 120, 120));
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
    }

    // 表格渲染
    public static void setTableRenderer(JTable table) {
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(Color.WHITE);
                    } else {
                        c.setBackground(new Color(240, 240, 240));
                    }
                }
                setHorizontalAlignment(JLabel.CENTER);
                return c;
            }
        });
    }

    public static void updateTable(List<Book> books, Map<String, Long> bookCounts, DefaultTableModel tableModel, JTable jTable) {
        // 清空表格
        tableModel.setRowCount(0);

        // 添加排序后的数据
        for (Book book : books) {
            tableModel.addRow(new Object[]{
                    book.getId(),
                    book.getTitle(),
                    book.getPrice(),
                    bookCounts.get(book.getId())
            });
        }

        // 重新应用渲染器
        View.setTableRenderer(jTable);
    }

    public static Object[][] initData(List<Book> books, Map<String, Long> bookCounts) {
        BookManageSystem bookManageSystem = BookManageSystem.getInstance();

//        bookManageSystem.loadDataFromFile();
        bookManageSystem.loadDataFromDatabase();

        Object[][] data = new Object[books.size()][4];
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            data[i][0] = book.getId();
            data[i][1] = book.getTitle();
            data[i][2] = book.getPrice();
            data[i][3] = bookCounts.get(book.getId());
        }
        return data;
    }

    public static JTable initTable(DefaultTableModel tableModel) {

        JTable jTable = new JTable(tableModel);
        jTable.setRowHeight(30);
        jTable.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        setTableHeaderStyle(jTable);
        setTableRenderer(jTable);
        return jTable;
    }
}
