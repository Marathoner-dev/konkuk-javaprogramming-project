package project;

import javax.swing.*;
import java.awt.*;

public class StopwatchPanel extends JPanel {
    private Stopwatch stopwatch;
    private JLabel timeLabel;
    private Timer uiTimer;

    private JButton btnStart;
    private JButton btnStop;
    private JButton btnRestart;
    private JButton btnReset;


    public StopwatchPanel() {
        this.stopwatch = new Stopwatch();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 2. 중앙: 실시간 시간 표시 라벨
        timeLabel = new JLabel("00:00:00", SwingConstants.CENTER);
        timeLabel.setFont(new Font("맑은 고딕", Font.BOLD, 55));
        add(timeLabel, BorderLayout.CENTER);

        // 3. 하단: 제어 버튼 4개
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnStart = new JButton("시작");
        btnStop = new JButton("정지");
        btnRestart = new JButton("재시작");
        btnReset = new JButton("초기화");

        for (JButton btn : new JButton[]{btnStart, btnStop, btnRestart, btnReset}) {
            btn.setPreferredSize(new Dimension(90, 40));
            buttonPanel.add(btn);
        }
        add(buttonPanel, BorderLayout.SOUTH);

        // 4. 0.1초마다 화면을 갱신하는 Swing Timer
        uiTimer = new Timer(100, e -> timeLabel.setText(stopwatch.getFormattedTime()));

        // 5. 버튼 이벤트 연결
        btnStart.addActionListener(e -> {
            if (stopwatch.start()) {
                uiTimer.start();
                updateButtons(true, false);
            }
        });

        btnStop.addActionListener(e -> {
            if (stopwatch.stop()) {
                uiTimer.stop();
                timeLabel.setText(stopwatch.getFormattedTime());
                updateButtons(false, true);
            }
        });

        btnRestart.addActionListener(e -> {
            if (stopwatch.restart()) {
                uiTimer.start();
                updateButtons(true, false);
            }
        });

        btnReset.addActionListener(e -> {
            uiTimer.stop();
            stopwatch.reset();
            timeLabel.setText("00:00:00");
            updateButtons(false, false);
        });

        updateButtons(false, false);
    }

    private void updateButtons(boolean isRunning, boolean hasStocked) {
        btnStart.setEnabled(!isRunning && !hasStocked);
        btnStop.setEnabled(isRunning);
        btnRestart.setEnabled(!isRunning && hasStocked);
        btnReset.setEnabled(isRunning || hasStocked);
    }
}