package project;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Set;

public class ExamPanel extends JPanel {
    private Set<Subject> subjects;

    private JComboBox<String> subjectComboBox;
    private JTextField dateField;
    private JTextField examNameField;
    private DefaultTableModel tableModel;
    private JTable examTable;

    public ExamPanel(Set<Subject> subjects) {
        this.subjects = subjects;
        setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        subjectComboBox = new JComboBox<>();
        dateField = new JTextField(8);
        examNameField = new JTextField(12);
        JButton examAdd = new JButton("시험 추가");

        inputPanel.add(new JLabel("과목:"));
        inputPanel.add(subjectComboBox);
        inputPanel.add(new JLabel("날짜(8자리):"));
        inputPanel.add(dateField);
        inputPanel.add(new JLabel("시험명:"));
        inputPanel.add(examNameField);
        inputPanel.add(examAdd);
        add(inputPanel, BorderLayout.NORTH);

        String[] columnNames = {"과목", "시험 이름", "시험일"};
        tableModel = new DefaultTableModel(columnNames, 0);
        examTable = new JTable(tableModel);
        examTable.setDefaultEditor(Object.class, null);
        add(new JScrollPane(examTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnDelete = new JButton("선택한 시험 삭제");
        bottomPanel.add(btnDelete);
        add(bottomPanel, BorderLayout.SOUTH);

        examAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addExam();
            }
        });

        btnDelete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteExam();
            }
        });

        refresh();
    }

    public void refresh() {
        subjectComboBox.removeAllItems();
        for (Subject sub : subjects) {
            subjectComboBox.addItem(sub.getName());
        }

        tableModel.setRowCount(0);
        for (Subject sub : subjects) {
            for (Exam exam : sub.getExams()) {
                tableModel.addRow(new Object[]{sub.getName(), exam.getExamName(), exam.getTheDay()});
            }
        }
    }

    private void addExam() {
        if (subjects.isEmpty()) {
            JOptionPane.showMessageDialog(this, "등록된 과목이 없습니다. 먼저 과목을 추가하세요.");
            return;
        }

        String selectedSubName = (String) subjectComboBox.getSelectedItem();
        String theDay = dateField.getText().trim();
        String examName = examNameField.getText().trim();

        if (theDay.length() != 8) {
            JOptionPane.showMessageDialog(this, "날짜는 8자리 숫자로 입력하세요. (예: 20261122)");
            return;
        }
        try {
            Integer.parseInt(theDay);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "날짜는 숫자로만 입력하세요. (예: 20261122)");
            return;
        }
        if (examName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "시험 이름을 입력하세요.");
            return;
        }

        for (Subject sub : subjects) {
            if (sub.getName().equals(selectedSubName)) {
                sub.getExams().add(new Exam(theDay, examName));
                break;
            }
        }

        dateField.setText("");
        examNameField.setText("");
        refresh();
    }

    private void deleteExam() {
        int selectedRow = examTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "삭제할 시험을 표에서 먼저 클릭하세요.");
            return;
        }

        int count = 0;
        for (Subject sub : subjects) {
            for (int i = 0; i < sub.getExams().size(); i++) {
                if (count == selectedRow) {
                    sub.getExams().remove(i);
                    refresh();
                    return;
                }
                count++;
            }
        }
    }
}

