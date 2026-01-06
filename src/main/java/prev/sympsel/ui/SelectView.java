package prev.sympsel.ui;

import prev.sympsel.entity.Book;
import prev.sympsel.entity.BookManageSystem;
import prev.sympsel.entity.ConstValue;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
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
        setFont(new Font("JetBrain Mono", Font.PLAIN, 16)); // 修正字体名

        initMenu();
        initData(); // 初始化数据
        initTable(); // 显示表格视图

        setVisible(true);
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
            String id = JOptionPane.showInputDialog(this, "请输入图书编号", "添加图书", JOptionPane.PLAIN_MESSAGE);
            if (!Book.checkId(id)) {
                JOptionPane.showMessageDialog(this, "图书编号格式错误（" + ConstValue.ID_LENGTH + "个字符）", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Map<String, Integer> bookCounts = bookManageSystem.getBookCounts();
            if (bookCounts.containsKey(id)) {
                JOptionPane.showMessageDialog(this, "图书编号已存在", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String title = JOptionPane.showInputDialog(this, "请输入图书名称", "添加图书", JOptionPane.PLAIN_MESSAGE);
            if (!Book.checkTitle(title)) {
                JOptionPane.showMessageDialog(this, "图书名称过长（大于50）或输入为空", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String price = JOptionPane.showInputDialog(this, "请输入图书价格", "添加图书", JOptionPane.PLAIN_MESSAGE);
            if (!Book.checkPrice(Double.parseDouble(price))) {
                JOptionPane.showMessageDialog(this, "非法的价格", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String count = JOptionPane.showInputDialog(this, "添加的图书数量", "添加图书", JOptionPane.PLAIN_MESSAGE);
            int cnt = Integer.parseInt(count);
            if (cnt <= 0) {
                JOptionPane.showMessageDialog(this, "非法的图书数量", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Book book = new Book(id, title, Double.parseDouble(price));
            bookManageSystem.addBook(book);
            bookManageSystem.modifyBookCount(book, cnt - 1);

            updateTable();
            bookManageSystem.saveData();
            JOptionPane.showMessageDialog(this, "添加成功", "成功", JOptionPane.INFORMATION_MESSAGE);
        });
        JMenuItem modifyBook = new JMenuItem("✏️ 修改图书信息");
        modifyBook.addActionListener(_ -> {
//            String title = JOptionPane.showInputDialog(this, "请输入图书名称", "添加图书", JOptionPane.PLAIN_MESSAGE);
//            Book book = bookManageSystem.findBookByTitle(title);
//            if (book == null) {
//                JOptionPane.showMessageDialog(this, "图书不存在", "错误", JOptionPane.ERROR_MESSAGE);
//                return;
//            }
//
//            String id = JOptionPane.showInputDialog(this, "请输入图书编号", "添加图书", JOptionPane.PLAIN_MESSAGE);
//            if (!Book.checkId(id)) {
//                JOptionPane.showMessageDialog(this, "图书编号格式错误（" + ConstValue.TITLE_MAX_LENGTH + "个字符）", "错误", JOptionPane.ERROR_MESSAGE);
//                return;
//            }
//
//            Map<String, Integer> bookCounts = bookManageSystem.getBookCounts();
//            if (bookCounts.containsKey(id)) {
//                JOptionPane.showMessageDialog(this, "图书编号已存在", "错误", JOptionPane.ERROR_MESSAGE);
//                return;
//            }
//
//            String title = JOptionPane.showInputDialog(this, "请输入图书名称", "添加图书", JOptionPane.PLAIN_MESSAGE);
//            if (!Book.checkTitle(title)) {
//                JOptionPane.showMessageDialog(this, "图书名称过长（大于50）或输入为空", "错误", JOptionPane.ERROR_MESSAGE);
//                return;
//            }
//
//            String price = JOptionPane.showInputDialog(this, "请输入图书价格", "添加图书", JOptionPane.PLAIN_MESSAGE);
//            if (!Book.checkPrice(Double.parseDouble(price))) {
//                JOptionPane.showMessageDialog(this, "非法的价格", "错误", JOptionPane.ERROR_MESSAGE);
//                return;
//            }
//            String count = JOptionPane.showInputDialog(this, "添加的图书数量", "添加图书", JOptionPane.PLAIN_MESSAGE);
//            int cnt = Integer.parseInt(count);
//            if (cnt <= 0) {
//                JOptionPane.showMessageDialog(this, "非法的图书数量", "错误", JOptionPane.ERROR_MESSAGE);
//                return;
//            }
//            Book book = new Book(id, title, Double.parseDouble(price));
//            bookManageSystem.addBook(book);
//            bookManageSystem.modifyBookCount(book, cnt - 1);
                    
        });
        JMenuItem removeBook = new JMenuItem("🗑️ 删除图书");
        removeBook.addActionListener(_ -> {
            String title = JOptionPane.showInputDialog(this, "请输入图书名称", "添加图书", JOptionPane.PLAIN_MESSAGE);
            Book book = bookManageSystem.findBookByTitle(title);
            if (book == null) {
                JOptionPane.showMessageDialog(this, "图书不存在", "错误", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            bookManageSystem.removeBook(book);
            updateTable();
            bookManageSystem.saveData();
        });
        addAll(functionJMenu, addBook, modifyBook, removeBook);

        // 导出菜单项
        JMenuItem exportToFileJMenuItem = new JMenuItem("导出到文件");
        JMenuItem exportToDatabaseJMenuItem = new JMenuItem("导出到数据库");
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
            bookManageSystem.saveData();
        });

        sortByIdDesc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.ID, false);
            updateTable();
            bookManageSystem.saveData();
        });

        sortByTitleAsc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.TITLE, true);
            updateTable();
            bookManageSystem.saveData();
        });

        sortByTitleDesc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.TITLE, false);
            updateTable();
            bookManageSystem.saveData();
        });

        sortByPriceAsc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.PRICE, true);
            updateTable();
            bookManageSystem.saveData();
        });

        sortByPriceDesc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.PRICE, false);
            updateTable();
            bookManageSystem.saveData();
        });

        sortByCountAsc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.COUNT, true);
            updateTable();
            bookManageSystem.saveData();
        });

        sortByCountDesc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.COUNT, false);
            updateTable();
            bookManageSystem.saveData();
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

        bookManageSystem.loadDataFromFile();

        List<Book> books = bookManageSystem.getBooks();
        Map<String, Integer> bookCounts = bookManageSystem.getBookCounts();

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
        Map<String, Integer> bookCounts = bookManageSystem.getBookCounts();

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
        bookManageSystem.saveData();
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
