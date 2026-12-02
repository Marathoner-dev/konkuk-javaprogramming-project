package project;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Set;

public class TodoPanel extends JPanel {
    private JPanel btnPanel = new JPanel();
    private JPanel menuPanel = new JPanel();
    String[] header = {"할 일", "과목", "마감일", "완료 여부"};
    DefaultTableModel model = new DefaultTableModel(header,0);
    public TodoPanel(Set<Subject> subjects){
        setLayout(new BorderLayout());
        JButton addBtn = new JButton("할 일 추가");
        JButton delBtn = new JButton("할 일 삭제");
        JButton editBtn = new JButton("할 일 수정");

        btnPanel.add(addBtn);
        btnPanel.add(delBtn);
        btnPanel.add(editBtn);

        for (Subject i : subjects){
            for (Todo j : i.getTodos()){
                model.addRow(new String[]{j.getTodoName(),i.getName(), j.getDeadLine(), j.getState().toString()});
            }
        }

        menuPanel.add(new JScrollPane(new JTable(model)));
        add(btnPanel, "North");
        add(menuPanel, "Center");
    }
}
