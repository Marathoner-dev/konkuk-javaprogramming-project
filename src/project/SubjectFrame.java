package project;

import javax.swing.*;
import java.awt.*;
import java.util.Set;

public class SubjectFrame extends JFrame {
    Set<Subject> subjects; // main에서 받기

    public SubjectFrame(Set<Subject> subjects) {
        super("과목 관리");
        this.subjects = subjects;

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        Container contentPane = getContentPane();
        contentPane.setLayout(new GridLayout(0, 1));

        // 과목 조회
        for (Subject sub : subjects) {
            JButton button = new JButton(sub.getName());
            contentPane.add(button);

            button.addActionListener(e -> {
                JOptionPane.showMessageDialog(this,
                        "과목명 : " + sub.getName()
                                + "\n할 일 개수 : " + sub.getTodos().size()
                                + "\n시험 개수 : " + sub.getExams().size()
                                + "\n오답 개수 : " + sub.getWrongAnswers().size());
            });
        }

        // 과목 추가
        JButton addBtn = new JButton("과목 추가");
        contentPane.add(addBtn);

        addBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "추가할 과목명");

            if (name == null || name.trim().isEmpty()) {
                return;
            }

            if (subjects.add(new Subject(name.trim()))) {
                JOptionPane.showMessageDialog(this, "과목이 추가되었습니다.");
                new SubjectFrame(subjects);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "이미 존재하는 과목입니다.");
            }
        });

        // 과목 삭제
        JButton deleteBtn = new JButton("과목 삭제");
        contentPane.add(deleteBtn);

        deleteBtn.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "삭제할 과목명");

            if (name == null) {
                return;
            }

            for (Subject sub : subjects) {
                if (sub.getName().equals(name.trim())) {
                    subjects.remove(sub);
                    JOptionPane.showMessageDialog(this, "삭제되었습니다.");
                    new SubjectFrame(subjects);
                    dispose();
                    return;
                }
            }

            JOptionPane.showMessageDialog(this, "존재하지 않는 과목입니다.");
        });

        // 뒤로 가기
        JButton backBtn = new JButton("뒤로 가기");
        contentPane.add(backBtn);

        backBtn.addActionListener(e -> {
            dispose();
        });

        setSize(400, 500);
        setLocationRelativeTo(null);
        setVisible(true);
    }

        public static void main() {
            Menu menu = new Menu();

            menu.getSubjects().add(new Subject("자바 프로그래밍"));
            menu.getSubjects().add(new Subject("선형대수학"));
            menu.getSubjects().add(new Subject("이산수학"));

            new SubjectFrame(menu.getSubjects());
        }
    }
