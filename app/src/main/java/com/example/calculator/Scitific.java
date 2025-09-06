package com.example.calculator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

public class Scitific extends AppCompatActivity {

    private TextView solutionTv, resultTv;
    private StringBuilder currentInput = new StringBuilder();
    private boolean isOpenBracketNext = true;
    private boolean isDegreeMode = true;

    Button calci;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scitific);

        solutionTv = findViewById(R.id.solution_Tv); // Expression
        resultTv = findViewById(R.id.result_Tv);     // Result
        calci = findViewById(R.id.Button_calsi);

        calci.setOnClickListener(v -> {
            Intent intent = new Intent(Scitific.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        setupButtons();
    }

    private void setupButtons() {
        int[] numberButtons = {
                R.id.Button_0, R.id.Button_1, R.id.Button_2, R.id.Button_3,
                R.id.Button_4, R.id.Button_5, R.id.Button_6, R.id.Button_7,
                R.id.Button_8, R.id.Button_9, R.id.Button_00
        };

        int[] operatorButtons = {
                R.id.Button_addition, R.id.Button_subtraction,
                R.id.Button_multiply, R.id.Button_division,
                R.id.Button_dot, R.id.Button_module,
                R.id.Button_power
        };

        for (int id : numberButtons) {
            MaterialButton btn = findViewById(id);
            btn.setOnClickListener(v -> appendToInput(btn.getText().toString()));
        }

        for (int id : operatorButtons) {
            MaterialButton btn = findViewById(id);
            btn.setOnClickListener(v -> appendToInput(btn.getText().toString()));
        }

        findViewById(R.id.Button_AC).setOnClickListener(v -> clearInput());
        findViewById(R.id.Button_back).setOnClickListener(v -> deleteLastChar());
        findViewById(R.id.Button_result).setOnClickListener(v -> calculateResult());
        findViewById(R.id.Button_blacket).setOnClickListener(v -> appendBracket());
        findViewById(R.id.Button_deg).setOnClickListener(v -> isDegreeMode = true);
        findViewById(R.id.Button_rad).setOnClickListener(v -> isDegreeMode = false);

        setFuncListener(R.id.Button_sin, "sin(");
        setFuncListener(R.id.Button_cos, "cos(");
        setFuncListener(R.id.Button_tan, "tan(");
        setFuncListener(R.id.Button_ln, "ln(");
        setFuncListener(R.id.Button_log, "log(");
        setFuncListener(R.id.Button_root, "sqrt(");
        setFuncListener(R.id.Button_pi, "π");
        setFuncListener(R.id.Button_e, "e");
        setFuncListener(R.id.Button_11, "!");
    }

    private void setFuncListener(int id, String value) {
        MaterialButton btn = findViewById(id);
        btn.setOnClickListener(v -> appendToInput(value));
    }

    private void appendToInput(String val) {
        currentInput.append(val);
        updateInputText();
    }

    private void appendBracket() {
        currentInput.append(isOpenBracketNext ? "(" : ")");
        isOpenBracketNext = !isOpenBracketNext;
        updateInputText();
    }

    private void clearInput() {
        currentInput.setLength(0);
        solutionTv.setText("");
        resultTv.setText("");
        isOpenBracketNext = true;
    }

    private void deleteLastChar() {
        int len = currentInput.length();
        if (len > 0) {
            char last = currentInput.charAt(len - 1);
            currentInput.deleteCharAt(len - 1);
            if (last == '(') isOpenBracketNext = true;
            else if (last == ')') isOpenBracketNext = false;
            updateInputText();
        }
    }

    private void updateInputText() {
        String expressionText = currentInput.toString();
        solutionTv.setText(expressionText);

        try {
            double result = evaluateExpression(expressionText);
            resultTv.setText(formatResult(result));
        } catch (Exception e) {
            resultTv.setText("");
        }
    }

    private void calculateResult() {
        try {
            String expressionText = currentInput.toString();
            double result = evaluateExpression(expressionText);
            solutionTv.setText(expressionText);
            resultTv.setText(formatResult(result));
        } catch (Exception e) {
            resultTv.setText("Error");
        }
    }

    private double evaluateExpression(String input) {
        input = input.replace("×", "*")
                .replace("÷", "/")
                .replace("π", String.valueOf(Math.PI))
                .replace("e", String.valueOf(Math.E));

        Expression expression = new ExpressionBuilder(input)
                .functions(
                        new net.objecthunter.exp4j.function.Function("sin", 1) {
                            @Override
                            public double apply(double... args) {
                                return isDegreeMode ? Math.sin(Math.toRadians(args[0])) : Math.sin(args[0]);
                            }
                        },
                        new net.objecthunter.exp4j.function.Function("cos", 1) {
                            @Override
                            public double apply(double... args) {
                                return isDegreeMode ? Math.cos(Math.toRadians(args[0])) : Math.cos(args[0]);
                            }
                        },
                        new net.objecthunter.exp4j.function.Function("tan", 1) {
                            @Override
                            public double apply(double... args) {
                                return isDegreeMode ? Math.tan(Math.toRadians(args[0])) : Math.tan(args[0]);
                            }
                        }
                )
                .build();

        return expression.evaluate();
    }

    private String formatResult(double result) {
        if (Double.isNaN(result) || Double.isInfinite(result)) {
            return "Invalid";
        }
        return (result == (long) result) ? String.valueOf((long) result) : String.valueOf(result);
    }
}
