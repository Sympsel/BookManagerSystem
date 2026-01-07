package prev.sympsel.ui;

import lombok.Getter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AddBookView extends JDialog {
    private JTextField idField;
    private JTextField titleField;
    private JTextField priceField;
    private JTextField countField;
    private JButton submitButton;
    private JButton cancelButton;

    @Getter
    private boolean confirmed = false;
    @Getter
    private String id;
    @Getter
    private String title;
    @Getter
    private double price;
    @Getter
    private int count;

    public AddBookView(JFrame parent) {
        super(parent, "添加图书", true);
        setSize(400, 300);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        initUI();
        initListeners();
    }

    private void initUI() {
        // 主面板
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // 图书编号
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;
        mainPanel.add(new JLabel("图书编号:"), gbc);

        idField = new JTextField();
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        mainPanel.add(idField, gbc);

        // 图书名称
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        mainPanel.add(new JLabel("图书名称:"), gbc);

        titleField = new JTextField();
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        mainPanel.add(titleField, gbc);

        // 图书价格
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        mainPanel.add(new JLabel("图书价格:"), gbc);

        priceField = new JTextField();
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        mainPanel.add(priceField, gbc);

        // 图书数量
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        mainPanel.add(new JLabel("图书数量:"), gbc);

        countField = new JTextField();
        countField.setText("1"); // 默认数量为1
        gbc.gridx = 1;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        mainPanel.add(countField, gbc);

        // 添加面板到对话框
        add(mainPanel, BorderLayout.CENTER);

        // 按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        submitButton = new JButton("提交");
        cancelButton = new JButton("取消");

        buttonPanel.add(submitButton);
        buttonPanel.add(cancelButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void initListeners() {
        submitButton.addActionListener(_ -> {
            if (validateInput()) {
                confirmed = true;
                dispose();
            }
        });

        cancelButton.addActionListener(_ -> {
            confirmed = false;
            dispose();
        });

        // 按Enter键提交
        getRootPane().setDefaultButton(submitButton);
    }

    private boolean validateInput() {
        id = idField.getText().trim();
        title = titleField.getText().trim();
        String priceText = priceField.getText().trim();
        String countText = countField.getText().trim();

        // 验证编号
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "图书编号不能为空", "输入错误", JOptionPane.ERROR_MESSAGE);
            idField.requestFocus();
            return false;
        }

        // 验证名称
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "图书名称不能为空", "输入错误", JOptionPane.ERROR_MESSAGE);
            titleField.requestFocus();
            return false;
        }

        // 验证价格
        try {
            price = Double.parseDouble(priceText);
            if (price <= 0) {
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
            count = Integer.parseInt(countText);
            if (count <= 0) {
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
}