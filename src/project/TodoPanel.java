package project;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Set;

public class TodoPanel extends JPanel {
    private Set<Subject> subjects;
    private JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    private JPanel menuPanel = new JPanel();
    private JPanel searchpanel = new JPanel();
    private JTextField searchField;
    private String[] header = {"할 일", "과목", "마감일", "완료 여부"};
    private DefaultTableModel model = new DefaultTableModel(header,0);
    private JComboBox<String> subjectComboBox;
    private JTextField dateField;
    private JTextField todoNameField;
    private JTable todoTable;
    private JComboBox<String> editOption;

    private int searchOption = 0;

    public TodoPanel(Set<Subject> subjects){
        this.subjects = subjects;
        setLayout(new BorderLayout());

        ButtonGroup group = new ButtonGroup();
        JRadioButton subBtn = new JRadioButton("과목", true);
        JRadioButton dateBtn = new JRadioButton("날짜");
        searchField = new JTextField(10);
        JButton searchBtn = new JButton("검색");
        searchBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchTodo();
            }
        });
        JButton progressBtn = new JButton("진척도 확인");
        progressBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new ProgressFrame(subjects);
            }
        });

        group.add(subBtn);
        group.add(dateBtn);

        subBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchOption = 0;
            }
        });
        dateBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchOption = 1;
            }
        });

        searchpanel.add(new JLabel("검색 기준 :"));
        searchpanel.add(subBtn);
        searchpanel.add(dateBtn);
        searchpanel.add(searchField);
        searchpanel.add(searchBtn);
        searchpanel.add(progressBtn);

        JButton addBtn = new JButton("추가");
        addBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addTodo();
            }
        });

        JButton editBtn = new JButton("수정");
        editBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                editTodo();
            }
        });

        subjectComboBox = new JComboBox<>();
        dateField = new JTextField(6);
        todoNameField = new JTextField(6);
        editOption = new JComboBox<>(new String[]{"삭제", "할 일", "마감일", "상태"});

        btnPanel.add(new JLabel("과목: "));
        btnPanel.add(subjectComboBox);
        btnPanel.add(new JLabel("마감일(8자리):"));
        btnPanel.add(dateField);
        btnPanel.add(new JLabel("할 일:"));
        btnPanel.add(todoNameField);
        btnPanel.add(addBtn);
        btnPanel.add(editOption);
        btnPanel.add(editBtn);

        initTable();

        todoTable = new JTable(model);
        menuPanel.add(new JScrollPane(todoTable));
        add(btnPanel, "South");
        add(menuPanel, "Center");
        add(searchpanel, "North");


    }
    private void initTable(){
        subjectComboBox.removeAllItems();
        for (Subject i : subjects) {
            subjectComboBox.addItem(i.getName());
        }

        model.setRowCount(0);
        for (Subject i : subjects){
            for (Todo j : i.getTodos()){
                model.addRow(new Object[]{j.getTodoName(),i.getName(), j.getDeadLine(), j.getState()});
            }
        }
    }

    private void searchTodo(){
        if(!searchField.getText().isEmpty()){
            if (searchOption == 0){
                model.setRowCount(0);
                for (Subject i : subjects){
                    if (i.getName().equals(searchField.getText())){
                        for (Todo j : i.getTodos()){
                            model.addRow(new Object[]{j.getTodoName(),i.getName(), j.getDeadLine(), j.getState()});
                        }
                    }
                }
            }
            else{
                model.setRowCount(0);
                for (Subject i : subjects){
                    for (Todo j : i.getTodos()){
                        if(j.getDeadLine().equals(searchField.getText())){
                            model.addRow(new Object[]{j.getTodoName(),i.getName(), j.getDeadLine(), j.getState()});
                        }
                    }
                }
            }
        }
        else{
            initTable();
        }
    }

    public void addTodo(){
        if (subjects.isEmpty()) {
            JOptionPane.showMessageDialog(this, "등록된 과목이 없습니다. 먼저 과목을 추가하세요.");
            return;
        }

        String selectedSubName = (String) subjectComboBox.getSelectedItem();
        String deadline = dateField.getText().trim();
        String todoName = todoNameField.getText().trim();

        if (deadline.length() != 8) {
            JOptionPane.showMessageDialog(this, "날짜는 8자리 숫자로 입력하세요. (예: 20261122)");
            return;
        }
        try {
            Integer.parseInt(deadline);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "날짜는 숫자로만 입력하세요. (예: 20261122)");
            return;
        }
        if (todoName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "시험 이름을 입력하세요.");
            return;
        }

        for (Subject sub : subjects) {
            if (sub.getName().equals(selectedSubName)) {
                sub.getTodos().add(new Todo(deadline, todoName));
                break;
            }
        }

        dateField.setText("");
        todoNameField.setText("");
        initTable();
    }

    public void editTodo(){
        int selectedRow = todoTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "수정할 할 일을 표에서 먼저 클릭하세요.");
            return;
        }
        String todoName = (String) todoTable.getValueAt(selectedRow, 0);
        String subjectName = (String) todoTable.getValueAt(selectedRow, 1);
        String deadLine = (String) todoTable.getValueAt(selectedRow, 2);
        Boolean state = (Boolean) todoTable.getValueAt(selectedRow, 3);

        if((editOption.getSelectedItem().equals("삭제"))){
            for (Subject sub : subjects) {
                for (int i = 0; i < sub.getTodos().size(); i++) {
                    Todo todo = sub.getTodos().get(i);
                    if (todo.getTodoName().equals(todoName)
                            && sub.getName().equals(subjectName)
                            && todo.getDeadLine().equals(deadLine)
                            && todo.getState().equals(state)) {
                        sub.getTodos().remove(i);
                        initTable();
                        return;
                    }
                }
            }
        }
        else if((editOption.getSelectedItem().equals("할 일"))){
            String name = JOptionPane.showInputDialog(this, "수정할 할 일 입력").trim();

            if(name.isEmpty()){
                JOptionPane.showMessageDialog(this, "수정할 내용을 입력하세요.");
                return;
            }

            for (Subject sub : subjects) {
                for (int i = 0; i < sub.getTodos().size(); i++) {
                    Todo todo = sub.getTodos().get(i);
                    if (todo.getTodoName().equals(todoName)
                            && sub.getName().equals(subjectName)
                            && todo.getDeadLine().equals(deadLine)
                            && todo.getState().equals(state)) {
                        sub.getTodos().get(i).setTodoName(name);
                        initTable();
                        return;
                    }
                }
            }
        }
        else if((editOption.getSelectedItem().equals("마감일"))){
            String date = JOptionPane.showInputDialog(this, "새로운 마감일을 입력하세요.").trim();

            if (date.length() != 8) {
                JOptionPane.showMessageDialog(this, "날짜는 8자리 숫자로 입력하세요. (예: 20261122)");
                return;
            }
            try {
                Integer.parseInt(date);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "날짜는 숫자로만 입력하세요. (예: 20261122)");
                return;
            }

            for (Subject sub : subjects) {
                for (int i = 0; i < sub.getTodos().size(); i++) {
                    Todo todo = sub.getTodos().get(i);
                    if (todo.getTodoName().equals(todoName)
                            && sub.getName().equals(subjectName)
                            && todo.getDeadLine().equals(deadLine)
                            && todo.getState().equals(state)) {
                        sub.getTodos().get(i).setDeadLine(date);
                        initTable();
                        return;
                    }
                }
            }
        }
        else if((editOption.getSelectedItem().equals("상태"))){
            for (Subject sub : subjects) {
                for (int i = 0; i < sub.getTodos().size(); i++) {
                    Todo todo = sub.getTodos().get(i);
                    if (todo.getTodoName().equals(todoName)
                            && sub.getName().equals(subjectName)
                            && todo.getDeadLine().equals(deadLine)
                            && todo.getState().equals(state)) {
                        sub.getTodos().get(i).setState(!sub.getTodos().get(i).getState());
                        initTable();
                        return;
                    }
                }
            }
        }
    }
}
