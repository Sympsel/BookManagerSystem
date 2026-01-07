package prev.sympsel.ui;

import prev.sympsel.dadabase.DatabaseManager;
import prev.sympsel.entity.Book;
import prev.sympsel.entity.BookManageSystem;
import prev.sympsel.entity.ConstValue;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Map;

// 参考符号集
// 🔍➕✏️🗑️🔄📊❓📖ℹ️✅📋❌📁
public class SelectView extends JFrame {
    private Object[][] data;
    private JTable jTable;
    private DefaultTableModel tableModel;
    public SelectView() {
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        // 修正字体名
        setFont(new Font("JetBrain Mono", Font.PLAIN, 16));

        // 初始化菜单
        initMenu();
        // 初始化数据
        initData();
        // 显示表格视图
        initTable();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });

        setVisible(true);
    }

    private void exitApplication() {
        BookManageSystem bookManageSystem = BookManageSystem.getInstance();

        try {
            // 保存数据到文件
            bookManageSystem.saveDataToFile();
            // 保存数据到数据库
            bookManageSystem.saveDataToDatabase();
            // 显示确认对话框
            int confirm = JOptionPane.showConfirmDialog(
                    SelectView.this,
                    "确定要退出程序吗？所有数据已保存。",
                    null,
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
            DatabaseManager.closeConnection();
        } catch (Exception ex) {
            // 保存失败处理
            int confirm = JOptionPane.showConfirmDialog(
                    SelectView.this,
                    "保存数据失败，确定要退出吗？\n" + ex.getMessage(),
                    "警告",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(1);
            }
        }
    }

    public void initMenu() {
        JMenuBar jMenuBar = new JMenuBar();
        JMenu functionJMenu = new JMenu("📋 功能");
        JMenu sortJMenu = new JMenu("📊 排序");
        JMenu exportJMenu = new JMenu("💾 导出");

        // 添加功能菜单项
        JMenuItem addBook = new JMenuItem("➕ 添加图书");
        BookManageSystem bookManageSystem = BookManageSystem.getInstance();
        addBook.addActionListener(_ -> {
            AddBookView addBookDialog = new AddBookView(this);
            addBookDialog.setVisible(true);

            if (addBookDialog.isConfirmed()) {
                String id = addBookDialog.getId();
                String title = addBookDialog.getTitle();
                double price = addBookDialog.getPrice();
                int count = addBookDialog.getCount();

                // 验证输入
                if (!Book.checkId(id)) {
                    JOptionPane.showMessageDialog(this,
                            String.format("图书编号格式错误（需 %d 个字符）", ConstValue.ID_LENGTH),
                            "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Map<String, Long> bookCounts = bookManageSystem.getBookCounts();
                if (bookCounts.containsKey(id)) {
                    JOptionPane.showMessageDialog(this, "图书编号已存在", "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!Book.checkTitle(title)) {
                    JOptionPane.showMessageDialog(this,
                            String.format("图书名称过长（最大 %d 个字符）或输入为空", ConstValue.TITLE_MAX_LENGTH),
                            "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                if (!Book.checkPrice(price)) {
                    JOptionPane.showMessageDialog(this,
                            String.format("价格格式错误（最大 %d 位数字）", ConstValue.PRICE_MAX_LENGTH),
                            "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 创建图书对象并添加到系统
                Book book = new Book(id, title, price);
                bookManageSystem.addBook(book);
                bookManageSystem.modifyBookCount(book, count - 1);

                updateTable();
                bookManageSystem.saveDataToFile();
                JOptionPane.showMessageDialog(this, "添加成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        JMenuItem modifyBook = new JMenuItem("✏️ 修改图书信息");
        modifyBook.addActionListener(_ -> {
            // 首先选择要修改的图书
            String title = JOptionPane.showInputDialog(this,
                    "请输入要修改的图书名称",
                    "选择图书",
                    JOptionPane.PLAIN_MESSAGE);

            if (title == null || title.trim().isEmpty()) {
                return; // 用户取消或输入为空
            }

            title = title.trim();
            Book book = bookManageSystem.findBookByTitle(title);
            if (book == null) {
                JOptionPane.showMessageDialog(this,
                        "未找到图书: " + title,
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 获取原始ID和当前数量
            String originalId = book.getId();
            long currentCount = bookManageSystem.getBookCounts().getOrDefault(originalId, 1L);

            // 打开修改对话框
            ModifyBookView modifyDialog = new ModifyBookView(this, book, originalId, currentCount);
            modifyDialog.setVisible(true);

            if (modifyDialog.isConfirmed()) {
                String newId = modifyDialog.getNewId();
                String newTitle = modifyDialog.getNewTitle();
                double newPrice = modifyDialog.getNewPrice();
                int newCount = modifyDialog.getNewCount();

                // 验证新编号
                if (!Book.checkId(newId)) {
                    JOptionPane.showMessageDialog(this,
                            String.format("图书编号格式错误（需 %d 个字符）", ConstValue.ID_LENGTH),
                            "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 检查新编号是否与其他图书冲突（除了自身）
                Map<String, Long> bookCounts = bookManageSystem.getBookCounts();
                if (!newId.equals(originalId) && bookCounts.containsKey(newId)) {
                    JOptionPane.showMessageDialog(this,
                            "图书编号已存在（与其他图书冲突）",
                            "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 验证新名称
                if (!Book.checkTitle(newTitle)) {
                    JOptionPane.showMessageDialog(this,
                            String.format("图书名称过长（最大 %d 个字符）或输入为空", ConstValue.TITLE_MAX_LENGTH),
                            "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 验证新价格
                if (!Book.checkPrice(newPrice)) {
                    JOptionPane.showMessageDialog(this,
                            String.format("价格格式错误（最大 %d 位数字）", ConstValue.PRICE_MAX_LENGTH),
                            "错误", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                // 执行修改操作
                bookManageSystem.removeBook(book); // 先移除旧记录

                // 创建新图书对象
                Book newBook = new Book(newId, newTitle, newPrice);
                bookManageSystem.addBook(newBook); // 添加新记录

                // 设置新数量
                if (newCount > 1) {
                    bookManageSystem.modifyBookCount(newBook, newCount - 1);
                }

                updateTable();
                bookManageSystem.saveDataToFile();
                JOptionPane.showMessageDialog(this,
                        String.format("修改成功！\n原图书：%s\n新图书：%s", title, newTitle),
                        "成功",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JMenuItem removeBook = new JMenuItem("🗑️ 删除图书");
        removeBook.addActionListener(_ -> {
            // 修改删除图书的逻辑
            String title = JOptionPane.showInputDialog(this,
                    "请输入要删除的图书名称",
                    "删除图书",
                    JOptionPane.PLAIN_MESSAGE);

            if (title == null || title.trim().isEmpty()) {
                return; // 用户取消或输入为空
            }

            title = title.trim();
            Book book = bookManageSystem.findBookByTitle(title);
            if (book == null) {
                JOptionPane.showMessageDialog(this,
                        "未找到图书: " + title,
                        "错误",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // 确认删除
            int confirm = JOptionPane.showConfirmDialog(this,
                    String.format("确定要删除图书 '%s' 吗？", title),
                    "确认删除",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                bookManageSystem.removeBook(book);
                updateTable();
                bookManageSystem.saveDataToFile();
                JOptionPane.showMessageDialog(this,
                        "删除成功",
                        "成功",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        addAll(functionJMenu, addBook, modifyBook, removeBook);

        // 导出菜单项
        JMenuItem exportToFileJMenuItem = new JMenuItem("导出到文件");
        exportToFileJMenuItem.addActionListener(_ -> {
            try {
                bookManageSystem.saveDataToFile();
                JOptionPane.showMessageDialog(this, "导出成功\n请到\"" + ConstValue.SAVE_PATH + "\"内查看", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "导出失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        JMenuItem exportToDatabaseJMenuItem = new JMenuItem("导出到数据库");
        exportToDatabaseJMenuItem.addActionListener(_ -> {
            try {
                bookManageSystem.saveDataToDatabase();
                JOptionPane.showMessageDialog(this, "导出成功\n请到" + ConstValue.DATABASE + "." + ConstValue.BOOKS_TABLE + "内查看", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "导出失败", "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        addAll(exportJMenu, exportToFileJMenuItem, exportToDatabaseJMenuItem);

        // 为每个排序类型创建子菜单
        JMenu idSortMenu = new JMenu("按编号排序");
        JMenuItem sortByIdAsc = new JMenuItem("升序");
        JMenuItem sortByIdDesc = new JMenuItem("降序");
        addAll(idSortMenu, sortByIdAsc, sortByIdDesc);

        JMenu titleSortMenu = new JMenu("按书名排序");
        JMenuItem sortByTitleAsc = new JMenuItem("升序");
        JMenuItem sortByTitleDesc = new JMenuItem("降序");
        titleSortMenu.add(sortByTitleAsc);
        titleSortMenu.add(sortByTitleDesc);

        JMenu priceSortMenu = new JMenu("按价格排序");
        JMenuItem sortByPriceAsc = new JMenuItem("升序");
        JMenuItem sortByPriceDesc = new JMenuItem("降序");
        priceSortMenu.add(sortByPriceAsc);
        priceSortMenu.add(sortByPriceDesc);

        JMenu countSortMenu = new JMenu("按数量排序");
        JMenuItem sortByCountAsc = new JMenuItem("升序");
        JMenuItem sortByCountDesc = new JMenuItem("降序");
        countSortMenu.add(sortByCountAsc);
        countSortMenu.add(sortByCountDesc);

        // 设置事件监听器
        sortByIdAsc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.ID, true);
            updateTable();
            bookManageSystem.saveDataToFile();
        });

        sortByIdDesc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.ID, false);
            updateTable();
            bookManageSystem.saveDataToFile();
        });

        sortByTitleAsc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.TITLE, true);
            updateTable();
            bookManageSystem.saveDataToFile();
        });

        sortByTitleDesc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.TITLE, false);
            updateTable();
            bookManageSystem.saveDataToFile();
        });

        sortByPriceAsc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.PRICE, true);
            updateTable();
            bookManageSystem.saveDataToFile();
        });

        sortByPriceDesc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.PRICE, false);
            updateTable();
            bookManageSystem.saveDataToFile();
        });

        sortByCountAsc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.COUNT, true);
            updateTable();
            bookManageSystem.saveDataToFile();
        });

        sortByCountDesc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.COUNT, false);
            updateTable();
            bookManageSystem.saveDataToFile();
        });

        // 添加到排序菜单
        addAll(sortJMenu, idSortMenu, titleSortMenu, priceSortMenu, countSortMenu);

        // 添加到菜单栏
        addAll(jMenuBar, functionJMenu, sortJMenu, exportJMenu);
        this.setJMenuBar(jMenuBar);
    }

    private void addAll(JMenuBar jMenuBar, JMenu... jMenus) {
        for (JMenu jMenu : jMenus) {
            jMenuBar.add(jMenu);
        }
    }

    private void addAll(JMenu jMenu, JMenuItem... jMenuItems) {
        for (JMenuItem jMenuItem : jMenuItems) {
            jMenu.add(jMenuItem);
        }
    }

    public void initTable() {
        String[] columns = {"图书编号", "图书名称", "图书价格", "图书数量"};
        tableModel = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        jTable = new JTable(tableModel);
        jTable.setRowHeight(30);
        jTable.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        // 设置表头样式
        JTableHeader header = jTable.getTableHeader();
        header.setFont(new Font("微软雅黑", Font.BOLD, 15));
        header.setBackground(new Color(120, 120, 120));
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);

        applyTableRenderer(jTable);
        JScrollPane scrollPane = new JScrollPane(jTable);
        add(scrollPane, BorderLayout.CENTER);
    }

    public void initData() {
        BookManageSystem bookManageSystem = BookManageSystem.getInstance();

//        bookManageSystem.loadDataFromFile();
        bookManageSystem.loadDataFromDatabase();

        List<Book> books = bookManageSystem.getBooks();
        Map<String, Long> bookCounts = bookManageSystem.getBookCounts();

        data = new Object[books.size()][4];
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            data[i][0] = book.getId();
            data[i][1] = book.getTitle();
            data[i][2] = book.getPrice();
            data[i][3] = bookCounts.get(book.getId());
        }
    }

    private void updateTable() {
        BookManageSystem bookManageSystem = BookManageSystem.getInstance();
        List<Book> books = bookManageSystem.getBooks();
        Map<String, Long> bookCounts = bookManageSystem.getBookCounts();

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
        applyTableRenderer(jTable);

        // 保存排序后的数据到文件（可选）
        bookManageSystem.saveDataToFile();
    }

    // 辅助方法：重新应用表格渲染器
    private void applyTableRenderer(JTable table) {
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
}
