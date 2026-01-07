package prev.sympsel.ui;

import prev.sympsel.entity.BookManageSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.DecimalFormat;

public class LimitAndAverageView extends JDialog {

    private final JTable dataTable;
    private final DefaultTableModel tableModel;

    public LimitAndAverageView(JFrame parent) {
        super(parent, "统计数据 - 最值、平均值与求和", true);
        setSize(600, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        // 初始化表格模型
        String[] columns = {"统计类型", "价格统计", "数量统计"};
        tableModel = new DefaultTableModel(columns, 0);
        dataTable = new JTable(tableModel);
        dataTable.setRowHeight(30);
        dataTable.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 设置表格样式
        dataTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 15));
        dataTable.getTableHeader().setBackground(new Color(120, 120, 120));
        dataTable.getTableHeader().setForeground(Color.WHITE);
        dataTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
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

        // 添加表格到滚动面板
        JScrollPane scrollPane = new JScrollPane(dataTable);
        add(scrollPane, BorderLayout.CENTER);

        // 添加刷新按钮面板
        JPanel buttonPanel = new JPanel();
        JButton refreshButton = new JButton("🔄 刷新数据");
        JButton closeButton = new JButton("❌ 关闭");

        refreshButton.addActionListener(_ -> loadStatistics());
        closeButton.addActionListener(_ -> {
            parent.setVisible(true);
            dispose();
        });

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);

        // 窗口关闭事件
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                parent.setVisible(true);
            }
        });

        // 加载统计数据
        loadStatistics();

        setVisible(true);
    }

    private void loadStatistics() {
        BookManageSystem bookManageSystem = BookManageSystem.getInstance();
        DecimalFormat priceFormat = new DecimalFormat("#.##");
        DecimalFormat countFormat = new DecimalFormat("#");

        // 清空表格
        tableModel.setRowCount(0);

        // 最大最小值
        double priceMax = bookManageSystem.getBookPriceMax();
        double priceMin = bookManageSystem.getBookPriceMin();
        long countMax = bookManageSystem.getBookCountMax();
        long countMin = bookManageSystem.getBookCountMin();

        tableModel.addRow(new Object[]{"最大值",
                priceFormat.format(priceMax) + " 元",
                countFormat.format(countMax) + " 本"});

        tableModel.addRow(new Object[]{"最小值",
                priceFormat.format(priceMin) + " 元",
                countFormat.format(countMin) + " 本"});

        // 平均值
        double priceAvg = bookManageSystem.getBookPriceAvg();
        long countAvg = bookManageSystem.getBookCountAvg();

        tableModel.addRow(new Object[]{"平均值",
                priceAvg >= 0 ? priceFormat.format(priceAvg) + " 元" : "暂无数据",
                countAvg >= 0 ? countFormat.format(countAvg) + " 本" : "暂无数据"});

        // 总和
        double priceSum = bookManageSystem.getBookPriceSum();
        int countSum = bookManageSystem.getBookCountSum();

        tableModel.addRow(new Object[]{"总和",
                priceFormat.format(priceSum) + " 元",
                countFormat.format(countSum) + " 本"});

        // 数量统计
        int bookCount = bookManageSystem.getBooks().size();
        long totalCountSum = bookManageSystem.getBookCounts().values().stream().mapToLong(Long::longValue).sum();

        tableModel.addRow(new Object[]{"总计",
                "图书种类: " + bookCount + " 种",
                "图书总数: " + totalCountSum + " 本"});
    }
}
