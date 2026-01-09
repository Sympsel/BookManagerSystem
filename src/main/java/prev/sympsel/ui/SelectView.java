package prev.sympsel.ui;

import prev.sympsel.dadabase.DatabaseManager;
import prev.sympsel.entity.Book;
import prev.sympsel.entity.BookManageSystem;
import prev.sympsel.entity.ConstValue;
import prev.sympsel.util.View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 查询视图 程序的主视图，通过菜单选项可以执行不同的功能
 */
public class SelectView extends SuperView {
    // 查询视图的构造方法
    public SelectView() {
        // 继承父类的属性，设置窗口大小，表格表头等内容
        super();
        setAlwaysOnTop(true);
        // 初始化菜单
        initMenu();
        // 初始化数据
        initData();
        // 显示表格视图
        initTable();

        // 设置默认退出操作
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });

        setVisible(true);
        BookManageSystem instance = BookManageSystem.getInstance();
        updateTableAndSave(instance.getBooks(), instance.getBookCounts());
    }

    // 退出程序时进行一些清理工作
    private void exitApplication() {
        BookManageSystem bookManageSystem = BookManageSystem.getInstance();

        try {
            // 先保存数据
            bookManageSystem.saveDataToFile();
            bookManageSystem.saveDataToDatabase();

            // 显示确认对话框
            int confirm = JOptionPane.showConfirmDialog(
                    SelectView.this,
                    "确定要退出程序吗？所有数据已保存。",
                    "确认退出",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (confirm == JOptionPane.YES_OPTION) {
                DatabaseManager.closeConnection();
                System.exit(0);
            } else {
                // 用户点击"否"或关闭对话框，取消退出
                setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            }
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
                DatabaseManager.closeConnection();
                System.exit(1);
            } else {
                // 用户取消退出
                setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            }
        }
    }

    // 初始化菜单选项，菜单包含程序的所有功能
    public void initMenu() {
        BookManageSystem bookManageSystem = BookManageSystem.getInstance();
        List<Book> books = bookManageSystem.getBooks();
        Map<String, Long> bookCounts = bookManageSystem.getBookCounts();

        JMenuBar jMenuBar = new JMenuBar();
        JMenu functionJMenu = new JMenu("📋功能");
        JMenu sortJMenu = new JMenu("📊 排序");
        JMenu searchJMenu = new JMenu("🔍 查找");
        JMenu exportJMenu = new JMenu("💾 导出");

        // 添加功能菜单项
        JMenuItem addBook = new JMenuItem("➕ 添加图书");

        addBook.addActionListener(_ -> {
            AddBookView addBookDialog = new AddBookView(this);
            addBookDialog.setVisible(true);

            if (addBookDialog.isConfirmed()) {
                // 从文本输入框中读入数据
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

                // 更新表格并保存数据
                updateTableAndSave(books, bookCounts);
                bookManageSystem.saveDataToFile();
                JOptionPane.showMessageDialog(this, "添加成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        // 修改功能菜单项
        JMenuItem modifyBook = new JMenuItem("✏️ 修改图书信息");
        modifyBook.addActionListener(_ -> {
            // 选择要修改的图书
            String title = JOptionPane.showInputDialog(this,
                    "请输入要修改的图书名称",
                    "选择图书",
                    JOptionPane.PLAIN_MESSAGE);

            if (title == null || title.trim().isEmpty()) {
                return;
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

                updateTableAndSave(bookManageSystem.getBooks(), bookManageSystem.getBookCounts());
                bookManageSystem.saveDataToDatabase();
                JOptionPane.showMessageDialog(this,
                        String.format("修改成功！\n原图书：%s\n新图书：%s", title, newTitle),
                        "成功",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        // 删除功能菜单项
        JMenuItem removeBook = new JMenuItem("🗑️ 删除图书");
        removeBook.addActionListener(_ -> {
            // 修改删除图书的逻辑
            String title = JOptionPane.showInputDialog(this,
                    "请输入要删除的图书名称",
                    "删除图书",
                    JOptionPane.PLAIN_MESSAGE);

            if (title == null || title.trim().isEmpty()) {
                return;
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
                updateTableAndSave(books, bookCounts);
                bookManageSystem.saveDataToFile();
                JOptionPane.showMessageDialog(this,
                        "删除成功",
                        "成功",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        });
        addAll(functionJMenu, addBook, modifyBook, removeBook);

        // 为每个排序类型创建子菜单
        JMenu idSortMenu = new JMenu("按编号排序");
        JMenuItem sortByIdAsc = new JMenuItem("升序");
        JMenuItem sortByIdDesc = new JMenuItem("降序");
        addAll(idSortMenu, sortByIdAsc, sortByIdDesc);

        JMenu titleSortMenu = new JMenu("按书名排序");
        JMenuItem sortByTitleAsc = new JMenuItem("升序");
        JMenuItem sortByTitleDesc = new JMenuItem("降序");
        addAll(titleSortMenu, sortByTitleAsc, sortByTitleDesc);

        JMenu priceSortMenu = new JMenu("按价格排序");
        JMenuItem sortByPriceAsc = new JMenuItem("升序");
        JMenuItem sortByPriceDesc = new JMenuItem("降序");
        addAll(priceSortMenu, sortByPriceAsc, sortByPriceDesc);

        JMenu countSortMenu = new JMenu("按数量排序");
        JMenuItem sortByCountAsc = new JMenuItem("升序");
        JMenuItem sortByCountDesc = new JMenuItem("降序");
        countSortMenu.add(sortByCountAsc);
        countSortMenu.add(sortByCountDesc);

        // 设置事件监听器
        sortByIdAsc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.ID, true);
            updateTableAndSave(books, bookCounts);
            bookManageSystem.saveDataToFile();
        });

        sortByIdDesc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.ID, false);
            updateTableAndSave(books, bookCounts);
            bookManageSystem.saveDataToFile();
        });

        sortByTitleAsc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.TITLE, true);
            updateTableAndSave(books, bookCounts);
            bookManageSystem.saveDataToFile();
        });

        sortByTitleDesc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.TITLE, false);
            updateTableAndSave(books, bookCounts);
            bookManageSystem.saveDataToFile();
        });

        sortByPriceAsc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.PRICE, true);
            updateTableAndSave(books, bookCounts);
            bookManageSystem.saveDataToFile();
        });

        sortByPriceDesc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.PRICE, false);
            updateTableAndSave(books, bookCounts);
            bookManageSystem.saveDataToFile();
        });

        sortByCountAsc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.COUNT, true);
            updateTableAndSave(books, bookCounts);
            bookManageSystem.saveDataToFile();
        });

        sortByCountDesc.addActionListener(_ -> {
            bookManageSystem.sortBy(BookManageSystem.SortType.COUNT, false);
            updateTableAndSave(books, bookCounts);
            bookManageSystem.saveDataToFile();
        });

        // 添加到排序菜单
        addAll(sortJMenu, idSortMenu, titleSortMenu, priceSortMenu, countSortMenu);

        // 查询菜单项
        JMenuItem queryByIDJMenuItem = new JMenuItem("🔍 按图书编号查询");
        queryByIDJMenuItem.addActionListener(_ -> {
            String id = JOptionPane.showInputDialog(this,
                    "请输入要查找的图书编号",
                    "选择图书",
                    JOptionPane.PLAIN_MESSAGE);

            if (id == null || id.trim().isEmpty()) {
                return;
            }

            List<Book> targetBooks = new ArrayList<>();
            Map<String, Long> targetBookCounts = new HashMap<>();
            for (Book book : books) {
                if (book.getId().contains(id)) {
                    targetBooks.add(book);
                    targetBookCounts.put(book.getId(), bookCounts.getOrDefault(book.getId(), 0L));
                }
            }
            new ResultSetView(targetBooks, targetBookCounts, this);
            this.setVisible(false);
        });
        JMenuItem queryByTitleJMenuItem = new JMenuItem("🔍 按图书名称查询");
        queryByTitleJMenuItem.addActionListener(_ -> {
            String title = JOptionPane.showInputDialog(this,
                    "请输入要查找的图书名称",
                    "选择图书",
                    JOptionPane.PLAIN_MESSAGE);

            if (title == null || title.trim().isEmpty()) {
                return;
            }

            List<Book> targetBooks = new ArrayList<>();
            Map<String, Long> targetBookCounts = new HashMap<>();
            for (Book book : books) {
                if (book.getTitle().contains(title)) {
                    targetBooks.add(book);
                    targetBookCounts.put(book.getId(), bookCounts.getOrDefault(book.getId(), 0L));
                }
            }
            new ResultSetView(targetBooks, targetBookCounts, this);
            this.setVisible(false);
        });
        JMenuItem queryBySQLJMenuItem = new JMenuItem("🔍 精细化查询");
        queryBySQLJMenuItem.addActionListener(_ -> new InputWindows(this));
        JMenuItem limitAndAverageJMenuItem = new JMenuItem("🔍 统计");
        limitAndAverageJMenuItem.addActionListener(_ -> new LimitAndAverageView(this));
        addAll(searchJMenu, limitAndAverageJMenuItem, queryByIDJMenuItem, queryByTitleJMenuItem, queryBySQLJMenuItem);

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
        // 导出菜单项快捷键 Ctrl + S
        exportToFileJMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));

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

        // 添加到菜单栏
        addAll(jMenuBar, functionJMenu, sortJMenu, searchJMenu, exportJMenu);
        this.setJMenuBar(jMenuBar);
    }

    /**
     * 添加菜单项
     *
     * @param jMenuBar 菜单栏
     * @param jMenus 菜单项
     */
    private void addAll(JMenuBar jMenuBar, JMenu... jMenus) {
        for (JMenu jMenu : jMenus) {
            jMenuBar.add(jMenu);
        }
    }

    /**
     * 添加菜单项
     *
     * @param jMenu 菜单
     * @param jMenuItems 菜单项
     */
    private void addAll(JMenu jMenu, JMenuItem... jMenuItems) {
        for (JMenuItem jMenuItem : jMenuItems) {
            jMenu.add(jMenuItem);
        }
    }

    public void initTable() {
        jTable = View.initTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(jTable);
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * 初始化数据
     */
    public void initData() {
        BookManageSystem bookManageSystem = BookManageSystem.getInstance();
        bookManageSystem.loadDataFromDatabase();

        List<Book> books = bookManageSystem.getBooks();
        Map<String, Long> bookCounts = bookManageSystem.getBookCounts();
        data = View.initData(books, bookCounts);
    }

    private void updateTableAndSave(List<Book> books, Map<String, Long> bookCounts) {
        View.updateTable(books, bookCounts, tableModel, jTable);
        BookManageSystem.getInstance().saveDataToFile();
    }
}
