package com.mostafa.xogame;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    final int[][] lines = {{0,1,2},{3,4,5},{6,7,8},{0,3,6},{1,4,7},{2,5,8},{0,4,8},{2,4,6}};
    final Button[] cells = new Button[9];
    final char[] board = new char[9];
    boolean xTurn = true, over = false, vsPhone = true;
    int xs = 0, os = 0, draws = 0;
    TextView status, score;
    Random rnd = new Random();

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("XO Game", "لعبة إكس أو"));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        CheckBox cb = new CheckBox(this);
        cb.setText(t("Play against the phone (you are X)", "العب ضد الموبايل (انت X)"));
        cb.setChecked(true);
        cb.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton v, boolean on) { vsPhone = on; xs = 0; os = 0; draws = 0; reset(); }
        });
        root.addView(cb);
        status = new TextView(this);
        status.setTextSize(20);
        status.setGravity(Gravity.CENTER);
        root.addView(status);
        score = new TextView(this);
        score.setGravity(Gravity.CENTER);
        root.addView(score);
        for (int r = 0; r < 3; r++) {
            LinearLayout row = new LinearLayout(this);
            for (int c = 0; c < 3; c++) {
                final int i = r * 3 + c;
                Button bt = new Button(this);
                bt.setTextSize(36);
                bt.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { play(i); } });
                cells[i] = bt;
                row.addView(bt, new LinearLayout.LayoutParams(0, dp(100), 1));
            }
            root.addView(row);
        }
        Button again = new Button(this);
        again.setText(t("New round", "جولة جديدة"));
        again.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { reset(); } });
        root.addView(again);
        setContentView(root);
        reset();
    }

    void reset() {
        for (int i = 0; i < 9; i++) { board[i] = ' '; cells[i].setText(""); }
        xTurn = true;
        over = false;
        refresh();
    }

    void refresh() {
        if (!over) status.setText(xTurn ? t("Turn: X", "الدور: X") : t("Turn: O", "الدور: O"));
        score.setText("X: " + xs + "   O: " + os + "   " + t("Draws: ", "تعادل: ") + draws);
    }

    char winner() {
        for (int[] l : lines) {
            if (board[l[0]] != ' ' && board[l[0]] == board[l[1]] && board[l[1]] == board[l[2]]) return board[l[0]];
        }
        return ' ';
    }

    boolean full() {
        for (char c : board) if (c == ' ') return false;
        return true;
    }

    void play(int i) {
        if (over || board[i] != ' ') return;
        if (vsPhone && !xTurn) return;
        put(i);
        if (!over && vsPhone && !xTurn) put(phoneMove());
    }

    void put(int i) {
        char m = xTurn ? 'X' : 'O';
        board[i] = m;
        cells[i].setText(String.valueOf(m));
        cells[i].setTextColor(xTurn ? Color.parseColor("#1565C0") : Color.parseColor("#C62828"));
        char w = winner();
        if (w != ' ') {
            over = true;
            if (w == 'X') xs++; else os++;
            status.setText(t("Winner: ", "الفائز: ") + w);
        } else if (full()) {
            over = true;
            draws++;
            status.setText(t("Draw", "تعادل"));
        } else {
            xTurn = !xTurn;
        }
        refresh();
    }

    int findLine(char who) {
        for (int[] l : lines) {
            int cnt = 0, empty = -1;
            for (int k : l) {
                if (board[k] == who) cnt++;
                else if (board[k] == ' ') empty = k;
            }
            if (cnt == 2 && empty >= 0) return empty;
        }
        return -1;
    }

    int phoneMove() {
        int m = findLine('O');
        if (m >= 0) return m;
        m = findLine('X');
        if (m >= 0) return m;
        if (board[4] == ' ') return 4;
        int[] corners = {0, 2, 6, 8};
        for (int k = 0; k < 4; k++) {
            int c = corners[(k + rnd.nextInt(4)) % 4];
            if (board[c] == ' ') return c;
        }
        for (int c = 0; c < 9; c++) if (board[c] == ' ') return c;
        return 0;
    }
}
