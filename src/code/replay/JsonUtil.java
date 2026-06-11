package code.replay;

import java.util.ArrayList;
import java.util.List;

public class JsonUtil {

    public static String toJson(GameState state) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"stepNumber\":").append(state.getStepNumber()).append(",");
        sb.append("\"board\":").append(boardToJson(state.getBoard())).append(",");
        sb.append("\"blackTurn\":").append(state.isBlackTurn()).append(",");
        sb.append("\"whiteEat\":").append(state.getWhiteEat()).append(",");
        sb.append("\"blackEat\":").append(state.getBlackEat()).append(",");
        sb.append("\"fromRow\":").append(state.getFromRow()).append(",");
        sb.append("\"fromCol\":").append(state.getFromCol()).append(",");
        sb.append("\"toRow\":").append(state.getToRow()).append(",");
        sb.append("\"toCol\":").append(state.getToCol()).append(",");
        sb.append("\"timestamp\":").append(state.getTimestamp());
        sb.append("}");
        return sb.toString();
    }

    public static String toJson(List<GameState> states) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < states.size(); i++) {
            sb.append(toJson(states.get(i)));
            if (i < states.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private static String boardToJson(int[][] board) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < board.length; i++) {
            sb.append("[");
            for (int j = 0; j < board[i].length; j++) {
                sb.append(board[i][j]);
                if (j < board[i].length - 1) {
                    sb.append(",");
                }
            }
            sb.append("]");
            if (i < board.length - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    public static GameState fromJson(String json) {
        GameState state = new GameState();
        json = json.trim();
        if (json.startsWith("{")) {
            json = json.substring(1, json.length() - 1);
        }

        int boardStart = json.indexOf("\"board\":[");
        int boardEnd = findMatchingBracket(json, boardStart + 8);
        String boardStr = json.substring(boardStart + 8, boardEnd + 1);
        state.setBoard(parseBoard(boardStr));

        String rest = json.substring(0, boardStart) + json.substring(boardEnd + 2);
        String[] pairs = splitTopLevel(rest, ',');

        for (String pair : pairs) {
            String[] kv = pair.split(":", 2);
            if (kv.length != 2) continue;
            String key = kv[0].trim().replaceAll("\"", "");
            String value = kv[1].trim();

            switch (key) {
                case "stepNumber":
                    state.setStepNumber(Integer.parseInt(value));
                    break;
                case "blackTurn":
                    state.setBlackTurn(Boolean.parseBoolean(value));
                    break;
                case "whiteEat":
                    state.setWhiteEat(Integer.parseInt(value));
                    break;
                case "blackEat":
                    state.setBlackEat(Integer.parseInt(value));
                    break;
                case "fromRow":
                    state.setFromRow(Integer.parseInt(value));
                    break;
                case "fromCol":
                    state.setFromCol(Integer.parseInt(value));
                    break;
                case "toRow":
                    state.setToRow(Integer.parseInt(value));
                    break;
                case "toCol":
                    state.setToCol(Integer.parseInt(value));
                    break;
                case "timestamp":
                    state.setTimestamp(Long.parseLong(value));
                    break;
            }
        }
        return state;
    }

    public static List<GameState> listFromJson(String json) {
        List<GameState> list = new ArrayList<GameState>();
        json = json.trim();
        if (json.startsWith("[")) {
            json = json.substring(1, json.length() - 1);
        }

        List<String> items = splitTopLevelArray(json);
        for (String item : items) {
            if (!item.trim().isEmpty()) {
                list.add(fromJson(item));
            }
        }
        return list;
    }

    private static int[][] parseBoard(String boardStr) {
        boardStr = boardStr.trim();
        if (boardStr.startsWith("[")) {
            boardStr = boardStr.substring(1, boardStr.length() - 1);
        }

        List<String> rows = splitTopLevelArray(boardStr);
        int[][] board = new int[rows.size()][];

        for (int i = 0; i < rows.size(); i++) {
            String rowStr = rows.get(i).trim();
            if (rowStr.startsWith("[")) {
                rowStr = rowStr.substring(1, rowStr.length() - 1);
            }
            String[] vals = rowStr.split(",");
            board[i] = new int[vals.length];
            for (int j = 0; j < vals.length; j++) {
                board[i][j] = Integer.parseInt(vals[j].trim());
            }
        }
        return board;
    }

    private static int findMatchingBracket(String str, int start) {
        int depth = 0;
        for (int i = start; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == '[' || c == '{') depth++;
            else if (c == ']' || c == '}') {
                depth--;
                if (depth == 0) return i;
            }
        }
        return str.length() - 1;
    }

    private static String[] splitTopLevel(String str, char delimiter) {
        List<String> parts = new ArrayList<String>();
        int depth = 0;
        int start = 0;
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == '[' || c == '{') depth++;
            else if (c == ']' || c == '}') depth--;
            else if (c == delimiter && depth == 0) {
                parts.add(str.substring(start, i));
                start = i + 1;
            }
        }
        if (start < str.length()) {
            parts.add(str.substring(start));
        }
        return parts.toArray(new String[0]);
    }

    private static List<String> splitTopLevelArray(String str) {
        List<String> parts = new ArrayList<String>();
        int depth = 0;
        int start = 0;
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (c == '[' || c == '{') depth++;
            else if (c == ']' || c == '}') depth--;
            else if (c == ',' && depth == 0) {
                parts.add(str.substring(start, i));
                start = i + 1;
            }
        }
        if (start < str.length()) {
            parts.add(str.substring(start));
        }
        return parts;
    }
}
