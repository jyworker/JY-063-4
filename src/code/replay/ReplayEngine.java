package code.replay;

import java.util.ArrayList;
import java.util.List;

public class ReplayEngine {

    public interface ReplayListener {
        void onStateChanged(GameState newState);
        void onPlaybackFinished();
    }

    public enum PlaybackSpeed {
        HALF(0.5, 2000),
        NORMAL(1.0, 1000),
        DOUBLE(2.0, 500),
        QUADRUPLE(4.0, 250);

        private final double multiplier;
        private final long intervalMs;

        PlaybackSpeed(double multiplier, long intervalMs) {
            this.multiplier = multiplier;
            this.intervalMs = intervalMs;
        }

        public double getMultiplier() {
            return multiplier;
        }

        public long getIntervalMs() {
            return intervalMs;
        }

        public static PlaybackSpeed fromMultiplier(double multiplier) {
            for (PlaybackSpeed s : values()) {
                if (Math.abs(s.multiplier - multiplier) < 0.01) {
                    return s;
                }
            }
            return NORMAL;
        }
    }

    private List<GameState> states;
    private int currentIndex;
    private PlaybackSpeed speed;
    private boolean isPlaying;
    private boolean isForward;
    private Thread playbackThread;
    private ReplayListener listener;
    private final Object playLock = new Object();

    public ReplayEngine() {
        this.states = new ArrayList<GameState>();
        this.currentIndex = -1;
        this.speed = PlaybackSpeed.NORMAL;
        this.isPlaying = false;
        this.isForward = true;
    }

    public ReplayEngine(List<GameState> states) {
        this();
        this.states = new ArrayList<GameState>(states);
        if (!this.states.isEmpty()) {
            this.currentIndex = 0;
        }
    }

    public void setListener(ReplayListener listener) {
        this.listener = listener;
    }

    public void recordState(GameState state) {
        states.add(state);
        if (currentIndex == -1) {
            currentIndex = 0;
        } else {
            currentIndex = states.size() - 1;
        }
    }

    public void recordState(int[][] board, boolean blackTurn, int whiteEat, int blackEat,
                            int fromRow, int fromCol, int toRow, int toCol) {
        int stepNum = states.size();
        GameState state = new GameState(stepNum, board, blackTurn, whiteEat, blackEat,
                                        fromRow, fromCol, toRow, toCol);
        recordState(state);
    }

    public List<GameState> getAllStates() {
        return new ArrayList<GameState>(states);
    }

    public int getTotalSteps() {
        return states.size();
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public GameState getCurrentState() {
        if (currentIndex >= 0 && currentIndex < states.size()) {
            return states.get(currentIndex);
        }
        return null;
    }

    public GameState getStateAt(int index) {
        if (index >= 0 && index < states.size()) {
            return states.get(index);
        }
        return null;
    }

    public boolean hasNext() {
        return currentIndex < states.size() - 1;
    }

    public boolean hasPrevious() {
        return currentIndex > 0;
    }

    public GameState next() {
        if (hasNext()) {
            currentIndex++;
            notifyStateChanged();
            return getCurrentState();
        }
        return null;
    }

    public GameState previous() {
        if (hasPrevious()) {
            currentIndex--;
            notifyStateChanged();
            return getCurrentState();
        }
        return null;
    }

    public GameState jumpTo(int index) {
        if (index >= 0 && index < states.size()) {
            currentIndex = index;
            notifyStateChanged();
            return getCurrentState();
        }
        return null;
    }

    public GameState goToStart() {
        return jumpTo(0);
    }

    public GameState goToEnd() {
        return jumpTo(states.size() - 1);
    }

    public void setSpeed(PlaybackSpeed speed) {
        this.speed = speed;
    }

    public void setSpeed(double multiplier) {
        this.speed = PlaybackSpeed.fromMultiplier(multiplier);
    }

    public PlaybackSpeed getSpeed() {
        return speed;
    }

    public boolean isPlaying() {
        return isPlaying;
    }

    public void playForward() {
        if (isPlaying) return;
        isForward = true;
        startPlayback();
    }

    public void playBackward() {
        if (isPlaying) return;
        isForward = false;
        startPlayback();
    }

    public void togglePlayPause() {
        if (isPlaying) {
            pause();
        } else {
            playForward();
        }
    }

    public void pause() {
        isPlaying = false;
        synchronized (playLock) {
            playLock.notifyAll();
        }
        if (playbackThread != null) {
            try {
                playbackThread.join(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        playbackThread = null;
    }

    public void stop() {
        pause();
        currentIndex = 0;
        notifyStateChanged();
    }

    private void startPlayback() {
        if (states.isEmpty()) return;
        isPlaying = true;

        playbackThread = new Thread(new Runnable() {
            @Override
            public void run() {
                while (isPlaying && !Thread.currentThread().isInterrupted()) {
                    boolean advanced = false;
                    if (isForward) {
                        if (hasNext()) {
                            next();
                            advanced = true;
                        }
                    } else {
                        if (hasPrevious()) {
                            previous();
                            advanced = true;
                        }
                    }

                    if (!advanced) {
                        isPlaying = false;
                        notifyPlaybackFinished();
                        return;
                    }

                    try {
                        synchronized (playLock) {
                            if (isPlaying) {
                                playLock.wait(speed.getIntervalMs());
                            }
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        }, "ReplayPlaybackThread");
        playbackThread.setDaemon(true);
        playbackThread.start();
    }

    private void notifyStateChanged() {
        if (listener != null) {
            GameState s = getCurrentState();
            if (s != null) {
                listener.onStateChanged(s);
            }
        }
    }

    private void notifyPlaybackFinished() {
        if (listener != null) {
            listener.onPlaybackFinished();
        }
    }

    public String toJson() {
        return JsonUtil.toJson(states);
    }

    public static ReplayEngine fromJson(String json) {
        List<GameState> states = JsonUtil.listFromJson(json);
        return new ReplayEngine(states);
    }

    public void saveToFile(String filePath) throws java.io.IOException {
        String json = toJson();
        java.io.FileWriter writer = new java.io.FileWriter(filePath);
        try {
            writer.write(json);
        } finally {
            writer.close();
        }
    }

    public static ReplayEngine loadFromFile(String filePath) throws java.io.IOException {
        java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(filePath));
        StringBuilder sb = new StringBuilder();
        String line;
        try {
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        } finally {
            reader.close();
        }
        return fromJson(sb.toString());
    }

    public void clear() {
        pause();
        states.clear();
        currentIndex = -1;
    }

    public boolean removeLastState() {
        if (states.size() > 1) {
            pause();
            states.remove(states.size() - 1);
            currentIndex = states.size() - 1;
            return true;
        }
        return false;
    }

    public static int[] findMove(int[][] before, int[][] after) {
        int fromRow = -1, fromCol = -1, toRow = -1, toCol = -1;
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                int bv = before[r][c];
                int av = after[r][c];
                if ((bv == 1 || bv == 2) && (av == 5)) {
                    fromRow = r;
                    fromCol = c;
                }
                if ((bv == 5) && (av == 1 || av == 2)) {
                    toRow = r;
                    toCol = c;
                }
            }
        }
        return new int[]{fromRow, fromCol, toRow, toCol};
    }
}
