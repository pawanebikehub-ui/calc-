package com.example.calculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.math.BigDecimal;
import java.math.MathContext;

public class MainActivity extends AppCompatActivity {
    private TextView display;
    private String current = "0";
    private BigDecimal stored = BigDecimal.ZERO;
    private String operator = null;
    private boolean startNewNumber = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        display = findViewById(R.id.display);

        int[] ids = {
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
            R.id.btnDot, R.id.btnAdd, R.id.btnSub, R.id.btnMul,
            R.id.btnDiv, R.id.btnEqual, R.id.btnClear, R.id.btnDelete,
            R.id.btnPercent, R.id.btnSign
        };
        for (int id : ids) {
            findViewById(id).setOnClickListener(this::onButtonClick);
        }
        updateDisplay();
    }

    private void onButtonClick(View view) {
        String value = ((Button) view).getText().toString();

        if (value.matches("[0-9]")) {
            enterDigit(value);
        } else {
            switch (value) {
                case ".": enterDecimal(); break;
                case "AC": clear(); break;
                case "⌫": deleteLast(); break;
                case "%": percent(); break;
                case "+/-": toggleSign(); break;
                case "+": case "−": case "×": case "÷":
                    chooseOperator(value); break;
                case "=": calculate(); break;
            }
        }
        updateDisplay();
    }

    private void enterDigit(String digit) {
        if (startNewNumber || "Error".equals(current)) {
            current = digit;
            startNewNumber = false;
        } else if (current.length() < 16) {
            current = current.equals("0") ? digit : current + digit;
        }
    }

    private void enterDecimal() {
        if (startNewNumber || "Error".equals(current)) {
            current = "0.";
            startNewNumber = false;
        } else if (!current.contains(".")) {
            current += ".";
        }
    }

    private void chooseOperator(String nextOperator) {
        if ("Error".equals(current)) clear();
        if (operator != null && !startNewNumber) calculate();
        stored = new BigDecimal(current);
        operator = nextOperator;
        startNewNumber = true;
    }

    private void calculate() {
        if (operator == null || startNewNumber || "Error".equals(current)) return;
        BigDecimal second = new BigDecimal(current);
        BigDecimal result;
        try {
            switch (operator) {
                case "+": result = stored.add(second); break;
                case "−": result = stored.subtract(second); break;
                case "×": result = stored.multiply(second); break;
                case "÷":
                    if (second.compareTo(BigDecimal.ZERO) == 0) {
                        current = "Error";
                        operator = null;
                        startNewNumber = true;
                        return;
                    }
                    result = stored.divide(second, MathContext.DECIMAL128);
                    break;
                default: return;
            }
            current = format(result);
            stored = result;
            operator = null;
            startNewNumber = true;
        } catch (ArithmeticException ex) {
            current = "Error";
            operator = null;
            startNewNumber = true;
        }
    }

    private void percent() {
        if (!"Error".equals(current)) {
            current = format(new BigDecimal(current).movePointLeft(2));
            startNewNumber = true;
        }
    }

    private void toggleSign() {
        if (!"Error".equals(current) && new BigDecimal(current).compareTo(BigDecimal.ZERO) != 0) {
            current = current.startsWith("-") ? current.substring(1) : "-" + current;
        }
    }

    private void deleteLast() {
        if ("Error".equals(current) || startNewNumber || current.length() <= 1
                || (current.length() == 2 && current.startsWith("-"))) {
            current = "0";
            startNewNumber = true;
        } else {
            current = current.substring(0, current.length() - 1);
        }
    }

    private void clear() {
        current = "0";
        stored = BigDecimal.ZERO;
        operator = null;
        startNewNumber = true;
    }

    private String format(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }

    private void updateDisplay() {
        display.setText(current);
    }
}
