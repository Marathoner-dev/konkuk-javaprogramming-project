package project;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class MainFrame extends JFrame {
    JPanel mainpanel = new JPanel(new BorderLayout());
    JPanel btnpanel = new JPanel();
    CardLayout cardLayout = new CardLayout();
    JPanel cardpanel = new JPanel(cardLayout);

    public MainFrame(String title) {
        super(title);
        this.setSize(600,500);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        initLayout();
        initPanel();
        this.setVisible(true);
    }

    private void initPanel() {
        StopwatchPanel stopwatchPanel = new StopwatchPanel();
        this.cardpanel.add(new JPanel(), "빈 패널");
        this.cardpanel.add(stopwatchPanel, "스탑워치");
        //여기에 만든패널 추가

    }

    private void initLayout() {
        JButton btn1 = new JButton("시험");
        JButton btn2 = new JButton("할 일");
        JButton btn3 = new JButton("과목");
        JButton btn4 = new JButton("스톱워치");
        btn4.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(cardpanel, "스탑워치");
            }
        });
        JButton btn5 = new JButton("오답 노트");
        JButton btn6 = new JButton("종료");
        btn6.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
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
