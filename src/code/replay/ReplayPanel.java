package code.replay;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ReplayPanel extends JPanel implements ReplayEngine.ReplayListener {

    private String path = System.getProperty("user.dir") + File.separator + "src" + File.separator + "resource" + File.separator;

    private ReplayEngine engine;
    private int[][] currentBoard;

    private BufferedImage background;
    private BufferedImage chessboard;
    private BufferedImage piece0;
    private BufferedImage piece01;
    private BufferedImage piece1;
    private BufferedImage piece11;
    private BufferedImage whiteer;
    private BufferedImage blacker;
    private BufferedImage downChesserTitle;

    private JLabel stepLabel;
    private JLabel turnLabel;
    private JLabel eatLabel;
    private JButton firstBtn;
    private JButton prevBtn;
    private JButton playBtn;
    private JButton nextBtn;
    private JButton lastBtn;
    private JSlider stepSlider;
    private JComboBox<String> speedCombo;
    private JButton closeBtn;
    private JButton saveBtn;
    private JButton loadBtn;

    private boolean isPlayingForward = true;

    public ReplayPanel(ReplayEngine engine) {
        this.engine = engine;
        this.engine.setListener(this);
        if (engine.getCurrentState() != null) {
            this.currentBoard = GameState.deepCopyBoard(engine.getCurrentState().getBoard());
        } else {
            this.currentBoard = new int[4][4];
        }
        initUI();
        loadImages();
        updateUIState();
    }

    private void loadImages() {
        try {
            background = ImageIO.read(new File(path + "image/background.png"));
            chessboard = ImageIO.read(new File(path + "image/chessboard.png"));
            piece0 = ImageIO.read(new File(path + "image/piece0.png"));
            piece01 = ImageIO.read(new File(path + "image/piece01.png"));
            piece1 = ImageIO.read(new File(path + "image/piece1.png"));
            piece11 = ImageIO.read(new File(path + "image/piece11.png"));
            whiteer = ImageIO.read(new File(path + "image/whiteer.png"));
            blacker = ImageIO.read(new File(path + "image/blacker.png"));
            downChesserTitle = ImageIO.read(new File(path + "image/downchessertitle.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void initUI() {
        setLayout(null);
        setBounds(0, 0, 965, 755);

        stepLabel = new JLabel("步数: 0 / 0");
        stepLabel.setFont(new Font("楷体", Font.BOLD, 24));
        stepLabel.setBounds(50, 300, 300, 40);
        stepLabel.setForeground(Color.WHITE);
        add(stepLabel);

        turnLabel = new JLabel("当前方: -");
        turnLabel.setFont(new Font("楷体", Font.BOLD, 24));
        turnLabel.setBounds(50, 350, 300, 40);
        turnLabel.setForeground(Color.WHITE);
        add(turnLabel);

        eatLabel = new JLabel("黑方吃子: 0  白方吃子: 0");
        eatLabel.setFont(new Font("楷体", Font.BOLD, 20));
        eatLabel.setBounds(50, 400, 400, 40);
        eatLabel.setForeground(Color.WHITE);
        add(eatLabel);

        int controlY = 650;
        int btnW = 70;
        int btnH = 40;
        int gap = 10;
        int startX = 150;

        firstBtn = new JButton("|<");
        firstBtn.setBounds(startX, controlY, btnW, btnH);
        firstBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                engine.goToStart();
            }
        });
        add(firstBtn);

        prevBtn = new JButton("<");
        prevBtn.setBounds(startX + btnW + gap, controlY, btnW, btnH);
        prevBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                engine.previous();
            }
        });
        add(prevBtn);

        playBtn = new JButton("▶");
        playBtn.setBounds(startX + (btnW + gap) * 2, controlY, btnW, btnH);
        playBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                togglePlay();
            }
        });
        add(playBtn);

        nextBtn = new JButton(">");
        nextBtn.setBounds(startX + (btnW + gap) * 3, controlY, btnW, btnH);
        nextBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                engine.next();
            }
        });
        add(nextBtn);

        lastBtn = new JButton(">|");
        lastBtn.setBounds(startX + (btnW + gap) * 4, controlY, btnW, btnH);
        lastBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                engine.goToEnd();
            }
        });
        add(lastBtn);

        JLabel speedLabel = new JLabel("速度:");
        speedLabel.setFont(new Font("楷体", Font.BOLD, 18));
        speedLabel.setBounds(startX + (btnW + gap) * 5 + 10, controlY, 60, btnH);
        speedLabel.setForeground(Color.WHITE);
        add(speedLabel);

        String[] speeds = {"0.5x", "1x", "2x", "4x"};
        speedCombo = new JComboBox<String>(speeds);
        speedCombo.setSelectedIndex(1);
        speedCombo.setBounds(startX + (btnW + gap) * 5 + 70, controlY + 5, 80, 30);
        speedCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String sel = (String) speedCombo.getSelectedItem();
                double m = Double.parseDouble(sel.replace("x", ""));
                engine.setSpeed(m);
            }
        });
        add(speedCombo);

        stepSlider = new JSlider(0, Math.max(0, engine.getTotalSteps() - 1), 0);
        stepSlider.setBounds(150, 700, 600, 40);
        stepSlider.setOpaque(false);
        stepSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (!stepSlider.getValueIsAdjusting()) {
                    engine.jumpTo(stepSlider.getValue());
                }
            }
        });
        add(stepSlider);

        closeBtn = new JButton("关闭回放");
        closeBtn.setBounds(800, 650, 120, 40);
        closeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                engine.pause();
                setVisible(false);
            }
        });
        add(closeBtn);

        saveBtn = new JButton("保存回放");
        saveBtn.setBounds(800, 580, 120, 40);
        saveBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveReplay();
            }
        });
        add(saveBtn);

        loadBtn = new JButton("加载回放");
        loadBtn.setBounds(800, 530, 120, 40);
        loadBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadReplay();
            }
        });
        add(loadBtn);
    }

    private void togglePlay() {
        if (engine.isPlaying()) {
            engine.pause();
        } else {
            if (engine.hasNext()) {
                engine.playForward();
                isPlayingForward = true;
            } else if (engine.hasPrevious()) {
                engine.playBackward();
                isPlayingForward = false;
            }
        }
    }

    private void saveReplay() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("replay_" + System.currentTimeMillis() + ".json"));
        int ret = fc.showSaveDialog(this);
        if (ret == JFileChooser.APPROVE_OPTION) {
            try {
                engine.saveToFile(fc.getSelectedFile().getAbsolutePath());
                JOptionPane.showMessageDialog(this, "回放保存成功！", "提示", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "保存失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadReplay() {
        JFileChooser fc = new JFileChooser();
        int ret = fc.showOpenDialog(this);
        if (ret == JFileChooser.APPROVE_OPTION) {
            try {
                ReplayEngine loaded = ReplayEngine.loadFromFile(fc.getSelectedFile().getAbsolutePath());
                this.engine.pause();
                this.engine = loaded;
                this.engine.setListener(this);
                stepSlider.setMaximum(Math.max(0, engine.getTotalSteps() - 1));
                engine.goToStart();
                JOptionPane.showMessageDialog(this, "回放加载成功！共 " + engine.getTotalSteps() + " 步", "提示", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "加载失败: " + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public void onStateChanged(GameState newState) {
        if (newState != null) {
            currentBoard = GameState.deepCopyBoard(newState.getBoard());
            updateUIState();
        }
        repaint();
    }

    @Override
    public void onPlaybackFinished() {
        updateUIState();
        repaint();
    }

    private void updateUIState() {
        GameState s = engine.getCurrentState();
        if (s == null) {
            stepLabel.setText("步数: 0 / 0");
            turnLabel.setText("当前方: -");
            eatLabel.setText("黑方吃子: 0  白方吃子: 0");
            playBtn.setText("▶");
            return;
        }
        stepLabel.setText("步数: " + s.getStepNumber() + " / " + (engine.getTotalSteps() - 1));
        turnLabel.setText("当前方: " + (s.isBlackTurn() ? "黑棋" : "白棋"));
        eatLabel.setText("黑方吃子: " + s.getBlackEat() + "  白方吃子: " + s.getWhiteEat());
        playBtn.setText(engine.isPlaying() ? "⏸" : "▶");

        if (stepSlider.getMaximum() != engine.getTotalSteps() - 1) {
            stepSlider.setMaximum(Math.max(0, engine.getTotalSteps() - 1));
        }
        if (stepSlider.getValue() != s.getStepNumber()) {
            stepSlider.setValue(s.getStepNumber());
        }

        firstBtn.setEnabled(engine.hasPrevious());
        prevBtn.setEnabled(engine.hasPrevious());
        nextBtn.setEnabled(engine.hasNext());
        lastBtn.setEnabled(engine.hasNext());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (background != null) {
            g.drawImage(background, 0, 0, null);
        }
        if (chessboard != null) {
            g.drawImage(chessboard, 360, 68, null);
        }

        GameState s = engine.getCurrentState();
        if (s != null && downChesserTitle != null) {
            g.drawImage(downChesserTitle, 0, 30, 213, 130, null);
            if (s.isBlackTurn() && blacker != null) {
                g.drawImage(blacker, 50, 160, 150, 75, null);
            } else if (!s.isBlackTurn() && whiteer != null) {
                g.drawImage(whiteer, 50, 160, 150, 75, null);
            }
        }

        if (currentBoard != null) {
            for (int row = 0; row < 4; row++) {
                for (int col = 0; col < 4; col++) {
                    int x = 480 + col * 90;
                    int y = 190 + row * 90;
                    switch (currentBoard[row][col]) {
                        case 1:
                            if (piece0 != null) g.drawImage(piece0, x, y, this);
                            break;
                        case 3:
                            if (piece01 != null) g.drawImage(piece01, x, y, this);
                            break;
                        case 2:
                            if (piece1 != null) g.drawImage(piece1, x, y, this);
                            break;
                        case 4:
                            if (piece11 != null) g.drawImage(piece11, x, y, this);
                            break;
                    }
                }
            }
        }
    }

    public void setEngine(ReplayEngine engine) {
        this.engine.pause();
        this.engine = engine;
        this.engine.setListener(this);
        stepSlider.setMaximum(Math.max(0, engine.getTotalSteps() - 1));
        engine.goToStart();
        repaint();
    }
}
