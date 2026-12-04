package project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashSet;
import java.util.Set;

public class MainFrame extends JFrame {
    JPanel mainpanel = new JPanel(new BorderLayout());
    JPanel btnpanel = new JPanel();
    CardLayout cardLayout = new CardLayout();
    JPanel cardpanel = new JPanel(cardLayout);
    StopwatchPanel stopwatchPanel;
    TodoPanel todoPanel;
    ExamPanel examPanel;

    private Set<Subject> subjects = new LinkedHashSet<>();
    private FileIO fileIO = new FileIO(this.getSubjects());
    private WrongAnswerNotePanel wrongAnswerNotePanel;

    public Set<Subject> getSubjects() {
        return subjects;
    }

    public MainFrame(String title) {
        super(title);
        this.setSize(600,500);
        this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                fileIO.save();
                dispose();
                System.exit(0);
            }
        });

        this.setLocationRelativeTo(null);
        fileIO.load();
        initLayout();
        initPanel();
        this.setVisible(true);
    }


    private void initPanel() {
        JPanel startPanel = new JPanel(new BorderLayout());
        JLabel startLabel = new JLabel("그린조아 스터디 플래너");
        startLabel.setFont(new Font("맑은 고딕", Font.BOLD, 40));
        startLabel.setHorizontalAlignment(SwingConstants.CENTER);
        startLabel.setVerticalAlignment(SwingConstants.CENTER);
        startPanel.add(startLabel, "Center");
        stopwatchPanel = new StopwatchPanel();
        todoPanel = new TodoPanel(this.getSubjects());
        examPanel = new ExamPanel(this.getSubjects());
        wrongAnswerNotePanel = new WrongAnswerNotePanel(this.getSubjects());
        this.cardpanel.add(startPanel, "시작 패널");
        this.cardpanel.add(todoPanel, "할 일");
        this.cardpanel.add(stopwatchPanel, "스탑워치");
        this.cardpanel.add(examPanel,"시험 관리");
        this.cardpanel.add(wrongAnswerNotePanel, "오답 노트");
        //여기에 만든패널 추가

    }

    private void initLayout() {
        JButton btn1 = new JButton("시험");
        btn1.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                examPanel.refresh();
                cardLayout.show(cardpanel,"시험 관리");
            }
        });
        JButton btn2 = new JButton("할 일");
        btn2.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                todoPanel.initTable();
                cardLayout.show(cardpanel, "할 일");
            }
        });
        JButton btn3 = new JButton("과목");
        btn3.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new SubjectFrame(getSubjects());
            }
        });
        JButton btn4 = new JButton("스톱워치");
        btn4.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(cardpanel, "스탑워치");
            }
        });
        JButton btn5 = new JButton("오답 노트");
        btn5.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                wrongAnswerNotePanel.refresh();
                cardLayout.show(cardpanel, "오답 노트");
            }
        });
        JButton btn6 = new JButton("저장 및 종료");
        btn6.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                fileIO.save();
                System.exit(0);
            }
        });
        btnpanel.add(btn1);
        btnpanel.add(btn2);
        btnpanel.add(btn3);
        btnpanel.add(btn4);
        btnpanel.add(btn5);
        btnpanel.add(btn6);
        this.add(mainpanel);
        this.mainpanel.add(btnpanel,"North");
        this.mainpanel.add(cardpanel,"Center");
    }

    static void main() {
        new MainFrame("그린조아 스터디플래너");
    }
}
