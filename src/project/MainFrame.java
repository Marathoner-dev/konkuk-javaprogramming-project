package project;

import javax.swing.*;

public class MainFrame extends JFrame {

    public MainFrame(String title) {
        super(title);
        this.setSize(500,500);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
        initLayout();
        this.setVisible(true);
    }

    private void initLayout() {

    }

    static void main() {
        new MainFrame("그린조아 스터디플래너");
    }
}
