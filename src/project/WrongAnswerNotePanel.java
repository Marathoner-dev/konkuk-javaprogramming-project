package project;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class WrongAnswerNotePanel extends JPanel {
    private static final String ALL_SUBJECTS = "전체";

    private final Set<Subject> subjects;
    private final JComboBox<String> filterComboBox;
    private final DefaultTableModel tableModel;
    private final JTable noteTable;
    private final JTextArea detailArea;

    // 테이블 각 행이 가리키는 (과목, 해당 과목 내 오답 인덱스) 매핑
    private final List<NoteEntry> displayedEntries = new ArrayList<>();

    private static class NoteEntry {
        final Subject subject;
        final int indexInSubject;

        NoteEntry(Subject subject, int indexInSubject) {
            this.subject = subject;
            this.indexInSubject = indexInSubject;
        }
    }

    public WrongAnswerNotePanel(Set<Subject> subjects) {
        this.subjects = subjects;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // 상단: 과목 필터
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterComboBox = new JComboBox<>();
        filterComboBox.addActionListener(e -> refreshTable());
        topPanel.add(new JLabel("과목 조회:"));
        topPanel.add(filterComboBox);
        add(topPanel, BorderLayout.NORTH);

        // 중앙: 오답 목록 테이블 + 선택한 오답 상세 보기
        String[] columnNames = {"과목", "문제", "내 답", "정답", "해설"};
        tableModel = new DefaultTableModel(columnNames, 0);
        noteTable = new JTable(tableModel);
        noteTable.setDefaultEditor(Object.class, null);
        noteTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        noteTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateDetailArea();
            }
        });

        detailArea = new JTextArea(5, 30);
        detailArea.setEditable(false);
        detailArea.setLineWrap(true);
        detailArea.setWrapStyleWord(true);
        detailArea.setText("표에서 오답을 선택하면 상세 내용이 표시됩니다.");

        JScrollPane tableScroll = new JScrollPane(noteTable);
        JScrollPane detailScroll = new JScrollPane(detailArea);
        detailScroll.setBorder(BorderFactory.createTitledBorder("상세 내용"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, tableScroll, detailScroll);
        splitPane.setResizeWeight(0.65);
        add(splitPane, BorderLayout.CENTER);

        // 하단: 추가 / 수정 / 삭제 버튼
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton addBtn = new JButton("오답 추가");
        JButton editBtn = new JButton("선택한 오답 수정");
        JButton deleteBtn = new JButton("선택한 오답 삭제");

        addBtn.addActionListener(e -> addWrongAnswer());
        editBtn.addActionListener(e -> editWrongAnswer());
        deleteBtn.addActionListener(e -> deleteWrongAnswer());

        bottomPanel.add(addBtn);
        bottomPanel.add(editBtn);
        bottomPanel.add(deleteBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        refresh();
    }

    public void refresh() {
        String prevSelected = (String) filterComboBox.getSelectedItem();
        filterComboBox.removeAllItems();
        filterComboBox.addItem(ALL_SUBJECTS);
        for (Subject sub : subjects) {
            filterComboBox.addItem(sub.getName());
        }
        if (prevSelected != null) {
            filterComboBox.setSelectedItem(prevSelected);
        }
        if (filterComboBox.getSelectedIndex() == -1) {
            filterComboBox.setSelectedItem(ALL_SUBJECTS);
        }
        refreshTable();
    }

    private void refreshTable() {
        String selectedFilter = (String) filterComboBox.getSelectedItem();
        if (selectedFilter == null) {
            selectedFilter = ALL_SUBJECTS;
        }

        tableModel.setRowCount(0);
        displayedEntries.clear();

        for (Subject sub : subjects) {
            if (!ALL_SUBJECTS.equals(selectedFilter) && !sub.getName().equals(selectedFilter)) {
                continue;
            }
            List<WrongAnswerNote> notes = sub.getWrongAnswers();
            for (int i = 0; i < notes.size(); i++) {
                WrongAnswerNote note = notes.get(i);
                displayedEntries.add(new NoteEntry(sub, i));
                tableModel.addRow(new Object[]{
                        sub.getName(),
                        note.getQuestion(),
                        note.getMyAnswer(),
                        note.getCorrectAnswer(),
                        note.getExplanation()
                });
            }
        }
        updateDetailArea();
    }

    private void updateDetailArea() {
        int row = noteTable.getSelectedRow();
        if (row < 0 || row >= displayedEntries.size()) {
            detailArea.setText("표에서 오답을 선택하면 상세 내용이 표시됩니다.");
            return;
        }
        NoteEntry entry = displayedEntries.get(row);
        WrongAnswerNote note = entry.subject.getWrongAnswers().get(entry.indexInSubject);
        detailArea.setText(
                "과목: " + entry.subject.getName() + "\n"
                        + "문제: " + note.getQuestion() + "\n"
                        + "내 답: " + note.getMyAnswer() + "\n"
                        + "정답: " + note.getCorrectAnswer() + "\n"
                        + "해설: " + note.getExplanation()
        );
        detailArea.setCaretPosition(0);
    }

    private void addWrongAnswer() {
        if (subjects.isEmpty()) {
            JOptionPane.showMessageDialog(this, "등록된 과목이 없습니다. 먼저 과목을 추가하세요.");
            return;
        }

        JComboBox<String> subjectBox = new JComboBox<>();
        for (Subject sub : subjects) {
            subjectBox.addItem(sub.getName());
        }
        String currentFilter = (String) filterComboBox.getSelectedItem();
        if (currentFilter != null && !ALL_SUBJECTS.equals(currentFilter)) {
            subjectBox.setSelectedItem(currentFilter);
        }

        JTextField questionField = new JTextField(20);
        JTextField myAnswerField = new JTextField(20);
        JTextField correctAnswerField = new JTextField(20);
        JTextField explanationField = new JTextField(20);

        JPanel form = createFormPanel(subjectBox, questionField, myAnswerField, correctAnswerField, explanationField);
        int result = JOptionPane.showConfirmDialog(this, form, "오답 추가", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String question = sanitize(questionField.getText());
        String myAnswer = sanitize(myAnswerField.getText());
        String correctAnswer = sanitize(correctAnswerField.getText());
        String explanation = sanitize(explanationField.getText());

        if (question.isEmpty() || correctAnswer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "문제 내용과 정답은 필수 입력 항목입니다.");
            return;
        }

        String selectedSubName = (String) subjectBox.getSelectedItem();
        Subject target = findSubjectByName(selectedSubName);
        if (target != null) {
            target.addWrongAnswer(new WrongAnswerNote(question, myAnswer, correctAnswer, explanation));
            refreshTable();
        }
    }

    private void editWrongAnswer() {
        int row = noteTable.getSelectedRow();
        if (row < 0 || row >= displayedEntries.size()) {
            JOptionPane.showMessageDialog(this, "수정할 오답을 표에서 먼저 선택하세요.");
            return;
        }

        NoteEntry entry = displayedEntries.get(row);
        WrongAnswerNote note = entry.subject.getWrongAnswers().get(entry.indexInSubject);

        JTextField questionField = new JTextField(note.getQuestion(), 20);
        JTextField myAnswerField = new JTextField(note.getMyAnswer(), 20);
        JTextField correctAnswerField = new JTextField(note.getCorrectAnswer(), 20);
        JTextField explanationField = new JTextField(note.getExplanation(), 20);

        JPanel form = createFormPanel(null, questionField, myAnswerField, correctAnswerField, explanationField);
        int result = JOptionPane.showConfirmDialog(this, form, "오답 수정 (" + entry.subject.getName() + ")", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        String question = sanitize(questionField.getText());
        String myAnswer = sanitize(myAnswerField.getText());
        String correctAnswer = sanitize(correctAnswerField.getText());
        String explanation = sanitize(explanationField.getText());

        if (question.isEmpty() || correctAnswer.isEmpty()) {
            JOptionPane.showMessageDialog(this, "문제 내용과 정답은 필수 입력 항목입니다.");
            return;
        }

        note.setQuestion(question);
        note.setMyAnswer(myAnswer);
        note.setCorrectAnswer(correctAnswer);
        note.setExplanation(explanation);
        refreshTable();
    }

    private void deleteWrongAnswer() {
        int row = noteTable.getSelectedRow();
        if (row < 0 || row >= displayedEntries.size()) {
            JOptionPane.showMessageDialog(this, "삭제할 오답을 표에서 먼저 선택하세요.");
            return;
        }

        NoteEntry entry = displayedEntries.get(row);
        int confirm = JOptionPane.showConfirmDialog(this, "선택한 오답을 삭제하시겠습니까?", "오답 삭제", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        entry.subject.removeWrongAnswer(entry.indexInSubject);
        refreshTable();
    }

    private JPanel createFormPanel(JComboBox<String> subjectBox,
                                 JTextField questionField,
                                 JTextField myAnswerField,
                                 JTextField correctAnswerField,
                                 JTextField explanationField) {
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        if (subjectBox != null) {
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.weightx = 0;
            form.add(new JLabel("과목:"), gbc);

            gbc.gridx = 1;
            gbc.weightx = 1;
            form.add(subjectBox, gbc);
            row++;
        }

        String[] labels = {"문제:", "내 답:", "정답:", "해설:"};
        JTextField[] fields = {questionField, myAnswerField, correctAnswerField, explanationField};
        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.weightx = 0;
            form.add(new JLabel(labels[i]), gbc);

            gbc.gridx = 1;
            gbc.weightx = 1;
            form.add(fields[i], gbc);
            row++;
        }
        return form;
    }

    private Subject findSubjectByName(String name) {
        for (Subject sub : subjects) {
            if (sub.getName().equals(name)) {
                return sub;
            }
        }
        return null;
    }

    // FileIO가 '|' 구분자와 줄바꿈을 사용하므로 저장 형식 손상 방지
    private String sanitize(String input) {
        return input.trim().replace("|", "/").replaceAll("[\\r\\n]+", " ");
    }
}
