package prev.sympsel.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// 参考符号集
// 🔍➕✏️🗑️🔄📊❓📖ℹ️✅📋❌📁

public class SuperView extends JFrame {
    JTable jTable;
    String[] columns = {"图书编号", "图书名称", "图书价格", "图书数量"};
    Object[][] data = new Object[0][4];
    DefaultTableModel tableModel;
    public SuperView() {
        setSize(800, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        setFont(new Font("JetBrain Mono", Font.PLAIN, 16));

        tableModel = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static String[] getColumns() {
        return new String[]{"图书编号", "图书名称", "图书价格", "图书数量"};
    }
}
