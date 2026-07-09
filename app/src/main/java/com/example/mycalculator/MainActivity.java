package com.example.mycalculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvExpression, tvResult;
    private StringBuilder expression = new StringBuilder();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);

        setNumericListeners();
        setOperatorListeners();
        setScientificListeners();

        View btnAc = findViewById(R.id.btnAc);
        if (btnAc != null) {
            btnAc.setOnClickListener(v -> {
                expression.setLength(0);
                tvExpression.setText("");
                tvResult.setText("0");
            });
        }

        View btnDel = findViewById(R.id.btnDel);
        if (btnDel != null) {
            btnDel.setOnClickListener(v -> {
                if (expression.length() > 0) {
                    expression.deleteCharAt(expression.length() - 1);
                    tvExpression.setText(expression.toString());
                }
            });
        }

        View btnEqual = findViewById(R.id.btnEqual);
        if (btnEqual != null) {
            btnEqual.setOnClickListener(v -> {
                try {
                    String result = calculate(expression.toString());
                    tvResult.setText(result);
                } catch (Exception e) {
                    tvResult.setText("Error");
                }
            });
        }
    }

    private void setNumericListeners() {
        int[] ids = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot};
        View.OnClickListener listener = v -> {
            Button b = (Button) v;
            expression.append(b.getText().toString());
            tvExpression.setText(expression.toString());
        };
        for (int id : ids) {
            View v = findViewById(id);
            if (v != null) v.setOnClickListener(listener);
        }
    }

    private void setOperatorListeners() {
        int[] ids = {R.id.btnAdd, R.id.btnSub, R.id.btnMul, R.id.btnDiv};
        View.OnClickListener listener = v -> {
            Button b = (Button) v;
            String op = b.getText().toString();
            if (expression.length() > 0) {
                char last = expression.charAt(expression.length() - 1);
                if (last == '+' || last == '-' || last == '×' || last == '÷') {
                    expression.deleteCharAt(expression.length() - 1);
                }
            }
            expression.append(op);
            tvExpression.setText(expression.toString());
        };
        for (int id : ids) {
            View v = findViewById(id);
            if (v != null) v.setOnClickListener(listener);
        }
    }

    private void setScientificListeners() {
        int[] ids = {R.id.btnSin, R.id.btnCos, R.id.btnTan, R.id.btnLog, R.id.btnOpenPar, R.id.btnClosePar, R.id.btnSqrt};
        View.OnClickListener listener = v -> {
            Button b = (Button) v;
            String text = b.getText().toString();
            switch (text) {
                case "sin":
                case "cos":
                case "tan":
                case "log":
                case "√":
                    expression.append(text).append("(");
                    break;
                default:
                    expression.append(text);
                    break;
            }
            tvExpression.setText(expression.toString());
        };
        for (int id : ids) {
            View v = findViewById(id);
            if (v != null) v.setOnClickListener(listener);
        }
    }

    private String calculate(String expr) {
        if (expr.isEmpty()) return "0";
        try {
            String normalized = expr.replace('×', '*').replace('÷', '/').replace('√', 's').replace("sin", "i").replace("cos", "c").replace("tan", "t").replace("log", "g").replace("ln", "l").replace("π", "p");
            double res = eval(normalized);
            if (res == (long) res) return String.format(Locale.US, "%d", (long) res);
            else return String.format(Locale.US, "%s", res);
        } catch (Exception e) {
            return "Error";
        }
    }

    public static double eval(final String str) {
        return new Object() {
            int pos = -1, ch;

            void nextChar() {
                ch = (++pos < str.length()) ? str.charAt(pos) : -1;
            }

            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }

            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < str.length()) throw new RuntimeException("Unexpected: " + (char)ch);
                return x;
            }

            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if      (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }

            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if      (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }

            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();

                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(str.substring(startPos, this.pos));
                } else if (ch >= 'a' && ch <= 'z') { // functions and constants
                    while (ch >= 'a' && ch <= 'z') nextChar();
                    String func = str.substring(startPos, this.pos);
                    if (func.equals("p")) x = Math.PI;
                    else if (func.equals("e")) x = Math.E;
                    else {
                        x = parseFactor();
                        if (func.equals("s")) x = Math.sqrt(x);
                        else if (func.equals("i")) x = Math.sin(Math.toRadians(x));
                        else if (func.equals("c")) x = Math.cos(Math.toRadians(x));
                        else if (func.equals("t")) x = Math.tan(Math.toRadians(x));
                        else if (func.equals("g")) x = Math.log10(x);
                        else if (func.equals("l")) x = Math.log(x);
                        else throw new RuntimeException("Unknown function: " + func);
                    }
                } else {
                    throw new RuntimeException("Unexpected: " + (char)ch);
                }

                if (eat('^')) x = Math.pow(x, parseFactor());

                return x;
            }
        }.parse();
    }
}
