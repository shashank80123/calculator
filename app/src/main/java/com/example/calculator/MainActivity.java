package com.example.calculator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

public class MainActivity extends AppCompatActivity {

    private TextView solutionTv, resultTv;
    private StringBuilder currentInput = new StringBuilder();
    private boolean isOpenBracketNext = true;

    private Button scientific;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        solutionTv = findViewById(R.id.solution_Tv);
        resultTv = findViewById(R.id.result_Tv);
        scientific = findViewById(R.id.s_calci);

        scientific.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Scitific.class);
            startActivity(intent);
        });

        setupButtonListeners();
    }

    private void setupButtonListeners() {
        int[] numberButtons = {
                R.id.Button_0, R.id.Button_1, R.id.Button_2, R.id.Button_3, R.id.Button_4,
                R.id.Button_5, R.id.Button_6, R.id.Button_7, R.id.Button_8, R.id.Button_9
        };

        int[] operatorButtons = {
                R.id.Button_addition, R.id.Button_subtraction, R.id.Button_multiply,
                R.id.Button_devide, R.id.Button_dot, R.id.Button_module
        };

        for (int id : numberButtons) {
            MaterialButton button = findViewById(id);
            button.setOnClickListener(view -> appendToInput(button.getText().toString()));
        }

        for (int id : operatorButtons) {
            MaterialButton button = findViewById(id);
            button.setOnClickListener(view -> appendToInput(button.getText().toString()));
        }

        findViewById(R.id.Button_c).setOnClickListener(view -> clearInput());
        findViewById(R.id.Button_result).setOnClickListener(view -> calculateResult());
        findViewById(R.id.back).setOnClickListener(view -> deleteLastCharacter());
        findViewById(R.id.Button_openbracket).setOnClickListener(view -> appendBracket());
        findViewById(R.id.Button_moduleAdd).setOnClickListener(view -> toggleSign());
    }

    private void appendToInput(String value) {
        currentInput.append(value);
        updateDisplay();
    }

    private void appendBracket() {
        currentInput.append(isOpenBracketNext ? "(" : ")");
        isOpenBracketNext = !isOpenBracketNext;
        updateDisplay();
    }

    private void clearInput() {
        currentInput.setLength(0);
        isOpenBracketNext = true;
        solutionTv.setText("");
        resultTv.setText("");
    }

    private void deleteLastCharacter() {
        if (currentInput.length() > 0) {
            char lastChar = currentInput.charAt(currentInput.length() - 1);
            currentInput.deleteCharAt(currentInput.length() - 1);
            if (lastChar == '(') isOpenBracketNext = true;
            else if (lastChar == ')') isOpenBracketNext = false;
            updateDisplay();
        }
    }

    private void toggleSign() {
        try {
            if (currentInput.length() > 0) {
                double value = evaluateExpression(currentInput.toString());
                value = -value;
                currentInput = new StringBuilder(String.valueOf(value));
                updateDisplay();
                resultTv.setText("");
            }
        } catch (Exception e) {
            resultTv.setText("त्रुटी"); // "Error" in Marathi
        }
    }

    private void calculateResult() {
        if (currentInput.length() == 0) {
            resultTv.setText("");
            return;
        }

        try {
            double result = evaluateExpression(currentInput.toString());
            resultTv.setText(formatResult(result));
        } catch (Exception e) {
            resultTv.setText("काहीतरी चुकलं! पुन्हा प्रयत्न करा.");
        }
    }

    private double evaluateExpression(String expression) {
        expression = expression.replace("×", "*").replace("÷", "/");
        Expression exp = new ExpressionBuilder(expression).build();
        return exp.evaluate();
    }

    private String formatResult(double result) {
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            return "Invalid";
        }
        if (result == (long) result) {
            return String.valueOf((long) result);
        } else {
            return String.valueOf(result);
        }
    }

    private void updateDisplay() {
        solutionTv.setText(currentInput.toString());
        try {
            double result = evaluateExpression(currentInput.toString());
            resultTv.setText(formatResult(result));
        } catch (Exception e) {
            resultTv.setText("");
        }
    }
}
