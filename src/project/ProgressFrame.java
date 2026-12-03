package project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedHashSet;
import java.util.Set;

public class ProgressFrame extends JFrame {
    private Container frame = getContentPane();
    private Set<Subject> subjects;

    private JComboBox<String> dateComboBox;
    private JComboBox<String> subjectComboBox;

    private JLabel dayLabel;
    private JProgressBar dayBar;

    private JLabel subLabel;
    private JProgressBar subBar;

    public ProgressFrame(Set<Subject> subjects) {
        super("진척도 확인");
        this.subjects = subjects;

        frame.setLayout(new GridLayout(2, 1));

        this.setSize(500, 350);
        this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        this.setLocationRelativeTo(null);

        initFrame();
        updateDateProgress();
        updateSubjectProgress();

        this.setVisible(true);
    }

    private void initFrame() {
        JPanel dayPanel = new JPanel(new BorderLayout(10, 10));
        JPanel subPanel = new JPanel(new BorderLayout(10, 10));
        JPanel dateSelectPanel = new JPanel();

        dateComboBox = new JComboBox<>();

        Set<String> dates = new LinkedHashSet<>();

        for (Subject sub : subjects) {
            for (Todo todo : sub.getTodos()) {
                dates.add(todo.getDeadLine());
            }
        }

        for (String date : dates) {
            dateComboBox.addItem(date);
        }

        dateSelectPanel.add(new JLabel("날짜: "));
        dateSelectPanel.add(dateComboBox);

        dayLabel = new JLabel("완료: 0 / 0", SwingConstants.CENTER);

        dayBar = new JProgressBar(0, 100);
        dayBar.setStringPainted(true);

        JPanel dayResultPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        dayResultPanel.add(dayLabel);
        dayResultPanel.add(dayBar);

        dayPanel.add(dateSelectPanel, BorderLayout.NORTH);
        dayPanel.add(dayResultPanel, BorderLayout.CENTER);

        dateComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateDateProgress();
            }
        });

        JPanel subjectSelectPanel = new JPanel();

        subjectComboBox = new JComboBox<>();

        for (Subject sub : subjects) {
            subjectComboBox.addItem(sub.getName());
        }

        subjectSelectPanel.add(new JLabel("과목: "));
        subjectSelectPanel.add(subjectComboBox);

        subLabel = new JLabel("완료: 0 / 0", SwingConstants.CENTER);

        subBar = new JProgressBar(0, 100);
        subBar.setStringPainted(true);

        JPanel subResultPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        subResultPanel.add(subLabel);
        subResultPanel.add(subBar);

        subPanel.add(subjectSelectPanel, BorderLayout.NORTH);
        subPanel.add(subResultPanel, BorderLayout.CENTER);

        subjectComboBox.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateSubjectProgress();
            }
        });

        frame.add(dayPanel);
        frame.add(subPanel);
    }

    private void updateDateProgress() {
        String date = (String) dateComboBox.getSelectedItem();

        int total = 0;
        int completed = 0;

        for (Subject sub : subjects) {
            for (Todo todo : sub.getTodos()) {
                if (todo.getDeadLine().equals(date)) {
                    total++;

                    if (todo.getState()) {
                        completed++;
                    }
                }
            }
        }

        int percent = 0;
        if (total != 0){
            percent = completed * 100 / total;
        }

        dayLabel.setText("완료: " + completed + " / " + total);
        dayBar.setValue(percent);
        dayBar.setString(percent + "%");
    }

    private void updateSubjectProgress() {
        String selectedSubject =
                (String) subjectComboBox.getSelectedItem();

        if (selectedSubject == null) {
            subLabel.setText("등록된 과목이 없습니다.");
            subBar.setValue(0);
            subBar.setString("0%");
            return;
        }

        for (Subject sub : subjects) {
            if (sub.getName().equals(selectedSubject)) {
                int total = sub.getTodos().size();
                int completed = 0;

                for (Todo todo : sub.getTodos()) {
                    if (todo.getState()) {
                        completed++;
                    }
                }

                int percent = 0;
                if (total != 0){
                    percent = completed * 100 / total;
                }

                subLabel.setText("완료: " + completed + " / " + total);
                subBar.setValue(percent);
                subBar.setString(percent + "%");

                return;
            }
        }
    }
}
