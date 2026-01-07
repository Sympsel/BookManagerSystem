package prev.sympsel.ui;

import prev.sympsel.entity.Book;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class ModifyBookView extends JDialog {
    private JTextField idField;
    private JTextField titleField;
    private JTextField priceField;
    private JTextField countField;
    private JButton submitButton;
    private JButton cancelButton;

    private boolean confirmed = false;
    private String originalId;
    private String originalTitle;
    private Book originalBook;

    private String newId;
    private String newTitle;
    private double newPrice;
    private int newCount;

    public ModifyBookView(JFrame parent, Book book, String originalId, long currentCount) {
        super(parent, "修改图书信息", true);
        this.originalBook = book;
        this.originalId = originalId;
        this.originalTitle = book.getTitle();

        setSize(400, 350);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        initUI(book, currentCount);
        initListeners();
    }

    private void initUI(Book book, long currentCount) {
        // 主面板
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // 原始信息提示
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        JLabel infoLabel = new JLabel("正在修改: " + originalTitle);
        infoLabel.setForeground(Color.BLUE);
        infoLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        mainPanel.add(infoLabel, gbc);

        // 分隔线
        gbc.gridy = 1;
        mainPanel.add(new JSeparator(), gbc);

        // 图书编号
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("新图书编号:"), gbc);

        idField = new JTextField(originalId);
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        mainPanel.add(idField, gbc);

        // 图书名称
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        mainPanel.add(new JLabel("新图书名称:"), gbc);

        titleField = new JTextField(book.getTitle());
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        mainPanel.add(titleField, gbc);

        // 图书价格
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        mainPanel.add(new JLabel("新图书价格:"), gbc);

        priceField = new JTextField(String.valueOf(book.getPrice()));
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        mainPanel.add(priceField, gbc);

        // 图书数量
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        mainPanel.add(new JLabel("新图书数量:"), gbc);

        countField = new JTextField(String.valueOf(currentCount));
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        mainPanel.add(countField, gbc);

        // 添加面板到对话框
        add(mainPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        submitButton = new JButton("提交修改");
        cancelButton = new JButton("取消");

        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void initListeners() {
        submitButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (validateInput()) {
                    confirmed = true;
                    dispose();
                }
            }
        });

        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                confirmed = false;
                dispose();
            }
        });

        // 按Enter键提交
        getRootPane().setDefaultButton(submitButton);
    }

    private boolean validateInput() {
        newId = idField.getText().trim();
        newTitle = titleField.getText().trim();
        String priceText = priceField.getText().trim();
        String countText = countField.getText().trim();

        // 验证编号
        if (newId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "图书编号不能为空", "输入错误", JOptionPane.ERROR_MESSAGE);
            idField.requestFocus();
            return false;
        }

        // 验证名称
        if (newTitle.isEmpty()) {
            JOptionPane.showMessageDialog(this, "图书名称不能为空", "输入错误", JOptionPane.ERROR_MESSAGE);
            titleField.requestFocus();
            return false;
        }

        // 验证价格
        try {
            newPrice = Double.parseDouble(priceText);
            if (newPrice <= 0) {
                JOptionPane.showMessageDialog(this, "价格必须大于0", "输入错误", JOptionPane.ERROR_MESSAGE);
                priceField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "请输入有效的价格", "输入错误", JOptionPane.ERROR_MESSAGE);
            priceField.requestFocus();
            return false;
        }

        // 验证数量
        try {
            newCount = Integer.parseInt(countText);
            if (newCount <= 0) {
                JOptionPane.showMessageDialog(this, "数量必须大于0", "输入错误", JOptionPane.ERROR_MESSAGE);
                countField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "请输入有效的数量", "输入错误", JOptionPane.ERROR_MESSAGE);
            countField.requestFocus();
            return false;
        }

        return true;
    }

    // Getter方法
    public boolean isConfirmed() {
        return confirmed;
    }

    public String getNewId() {
        return newId;
    }

    public String getNewTitle() {
        return newTitle;
    }

    public double getNewPrice() {
        return newPrice;
    }

    public int getNewCount() {
        return newCount;
    }

    public Book getOriginalBook() {
        return originalBook;
    }

    public String getOriginalId() {
        return originalId;
    }
}