package com.guru.calculatorapp;

import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.HorizontalScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    TextView txtLine1, txtLine2;
    HorizontalScrollView scrollLine1, scrollLine2;

    String expression = "";
    String currentNumber = "";
    boolean resultShown = false;

    boolean percentMode = false;
    String percentOriginal = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtLine1 = findViewById(R.id.txtLine1);
        txtLine2 = findViewById(R.id.txtLine2);

        scrollLine1 = findViewById(R.id.scrollLine1);
        scrollLine2 = findViewById(R.id.scrollLine2);

        showInitialDisplay();
    }

    public void numberClick(View view) {
        TextView clickedView = (TextView) view;
        String value = clickedView.getText().toString();

        if (resultShown) {
            expression = "";
            currentNumber = "";
            resultShown = false;
            percentMode = false;
            percentOriginal = "";
        }

        if (percentMode) {
            currentNumber = "";
            percentOriginal = "";
            percentMode = false;
        }

        if (value.equals(".")) {
            if (currentNumber.contains(".")) return;

            if (currentNumber.isEmpty()) {
                currentNumber = "0";
            } else if (currentNumber.equals("-")) {
                currentNumber = "-0";
            }
        }

        if (value.equals("00")) {
            if (currentNumber.isEmpty() || currentNumber.equals("0") || currentNumber.equals("-")) return;
        }

        if (currentNumber.equals("0") && !value.equals(".")) {
            currentNumber = value;
        } else if (currentNumber.equals("-0") && !value.equals(".")) {
            currentNumber = "-" + value;
        } else {
            currentNumber += value;
        }

        showTypingDisplay();
    }

    public void operatorClick(View view) {
        TextView clickedView = (TextView) view;
        String op = clickedView.getText().toString();

        if (resultShown) {
            expression = currentNumber + op;
            currentNumber = "";
            resultShown = false;
            percentMode = false;
            percentOriginal = "";
            showTypingDisplay();
            return;
        }

        if (expression.isEmpty() && currentNumber.isEmpty() && isMinus(op)) {
            currentNumber = "-";
            showTypingDisplay();
            return;
        }

        if (endsWithOperator(expression) && currentNumber.isEmpty() && isMinus(op)) {
            currentNumber = "-";
            showTypingDisplay();
            return;
        }

        if (!isCompleteNumber(currentNumber)) {
            if (endsWithOperator(expression) && !isMinus(op)) {
                expression = expression.substring(0, expression.length() - 1) + op;
                showTypingDisplay();
            }
            return;
        }

        expression += getDisplayCurrentNumber() + op;
        currentNumber = "";
        percentMode = false;
        percentOriginal = "";

        showTypingDisplay();
    }

    public void equalClick(View view) {
        String displayExpression = expression + getDisplayCurrentNumber();
        String evalExpression = stripTrailingOperator(displayExpression);

        if (evalExpression.isEmpty()) return;
        if (!hasBinaryOperator(evalExpression) && !evalExpression.endsWith("%")) return;

        try {
            double result = evaluateExpression(evalExpression);
            String finalResult = formatResult(result);

            animateFinalResult(evalExpression, finalResult);

            expression = "";
            currentNumber = finalResult;
            resultShown = true;
            percentMode = false;
            percentOriginal = "";

        } catch (ArithmeticException e) {
            showError();
        } catch (Exception e) {
            txtLine2.setText("");
            scrollLine2.post(() -> scrollLine2.scrollTo(0, 0));
        }
    }

    public void clearClick(View view) {
        expression = "";
        currentNumber = "";
        resultShown = false;
        percentMode = false;
        percentOriginal = "";
        showInitialDisplay();
    }

    public void deleteClick(View view) {
        if (resultShown) {
            clearClick(view);
            return;
        }

        if (percentMode) {
            currentNumber = percentOriginal;
            percentOriginal = "";
            percentMode = false;
            showTypingDisplay();
            return;
        }

        if (!currentNumber.isEmpty()) {
            currentNumber = currentNumber.substring(0, currentNumber.length() - 1);
        } else if (!expression.isEmpty()) {
            expression = expression.substring(0, expression.length() - 1);
        }

        showTypingDisplay();
    }

    public void percentClick(View view) {
        if (!isCompleteNumber(currentNumber)) return;
        if (percentMode) return;

        percentOriginal = currentNumber;

        double value = Double.parseDouble(currentNumber) / 100;
        currentNumber = formatResult(value);

        percentMode = true;
        showTypingDisplay();
    }

    private void showInitialDisplay() {
        txtLine1.setText("");

        txtLine2.setText("0");
        txtLine2.setTextColor(Color.WHITE);
        txtLine2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 62);

        scrollLine1.post(() -> scrollLine1.scrollTo(0, 0));
        scrollLine2.post(() -> scrollLine2.scrollTo(0, 0));
    }

    private void showTypingDisplay() {
        String displayExpression = expression + getDisplayCurrentNumber();

        if (displayExpression.isEmpty()) {
            showInitialDisplay();
            return;
        }

        txtLine1.setText(displayExpression);
        txtLine1.setTextColor(Color.WHITE);
        txtLine1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 62);
        scrollToEnd(scrollLine1);

        String evalExpression = stripTrailingOperator(displayExpression);

        try {
            if (percentMode && expression.isEmpty()) {
                txtLine2.setText(currentNumber);
                txtLine2.setTextColor(Color.parseColor("#8A8A8A"));
                txtLine2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 32);
                scrollToStart(scrollLine2);
                return;
            }

            if (hasBinaryOperator(evalExpression)) {
                double previewResult = evaluateExpression(evalExpression);
                String previewText = formatResult(previewResult);

                txtLine2.setText(previewText);
                txtLine2.setTextColor(Color.parseColor("#8A8A8A"));
                txtLine2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 32);
                scrollToStart(scrollLine2);
            } else {
                txtLine2.setText("");
                scrollLine2.post(() -> scrollLine2.scrollTo(0, 0));
            }

        } catch (ArithmeticException e) {
            txtLine2.setText("Cannot divide by 0");
            txtLine2.setTextColor(Color.parseColor("#8A8A8A"));
            txtLine2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
            scrollToStart(scrollLine2);
        } catch (Exception e) {
            txtLine2.setText("");
            scrollLine2.post(() -> scrollLine2.scrollTo(0, 0));
        }
    }

    private String getDisplayCurrentNumber() {
        if (percentMode) {
            return percentOriginal + "%";
        }
        return currentNumber;
    }

    private boolean isCompleteNumber(String value) {
        return !value.isEmpty()
                && !value.equals("-")
                && !value.equals(".")
                && !value.equals("-.");
    }

    private boolean isMinus(String value) {
        return value.equals("-") || value.equals("−");
    }

    private boolean endsWithOperator(String value) {
        if (value.isEmpty()) return false;

        char last = value.charAt(value.length() - 1);

        return last == '+'
                || last == '-'
                || last == '−'
                || last == '*'
                || last == '×'
                || last == '/'
                || last == '÷';
    }

    private String stripTrailingOperator(String value) {
        while (!value.isEmpty() && endsWithOperator(value)) {
            if (value.equals("-") || value.equals("−")) {
                break;
            }
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    private boolean hasBinaryOperator(String value) {
        String normalized = normalizeExpression(value);

        for (int i = 0; i < normalized.length(); i++) {
            char ch = normalized.charAt(i);

            if (isOperatorChar(ch)) {
                if (ch == '-' && (i == 0 || isOperatorChar(normalized.charAt(i - 1)))) {
                    continue;
                }
                return true;
            }
        }

        return false;
    }

    private double evaluateExpression(String value) {
        String normalized = normalizeExpression(value);
        int[] index = new int[]{0};

        double result = parseNumber(normalized, index);

        while (index[0] < normalized.length()) {
            char op = normalized.charAt(index[0]);
            index[0]++;

            double nextNumber = parseNumber(normalized, index);

            switch (op) {
                case '+':
                    result += nextNumber;
                    break;

                case '-':
                    result -= nextNumber;
                    break;

                case '*':
                    result *= nextNumber;
                    break;

                case '/':
                    if (nextNumber == 0) throw new ArithmeticException();
                    result /= nextNumber;
                    break;
            }
        }

        return result;
    }

    private double parseNumber(String value, int[] index) {
        int i = index[0];
        boolean negative = false;

        if (i < value.length() && value.charAt(i) == '-') {
            negative = true;
            i++;
        }

        StringBuilder number = new StringBuilder();

        if (negative) number.append("-");

        boolean hasDigit = false;
        boolean hasDot = false;

        while (i < value.length()) {
            char ch = value.charAt(i);

            if (Character.isDigit(ch)) {
                number.append(ch);
                hasDigit = true;
                i++;
            } else if (ch == '.') {
                if (hasDot) break;
                number.append(ch);
                hasDot = true;
                i++;
            } else {
                break;
            }
        }

        // Support scientific notation like 9.999E20
        if (i < value.length() && (value.charAt(i) == 'E' || value.charAt(i) == 'e')) {
            number.append(value.charAt(i));
            i++;

            if (i < value.length() && (value.charAt(i) == '+' || value.charAt(i) == '-')) {
                number.append(value.charAt(i));
                i++;
            }

            boolean hasExponentDigit = false;

            while (i < value.length() && Character.isDigit(value.charAt(i))) {
                number.append(value.charAt(i));
                hasExponentDigit = true;
                i++;
            }

            if (!hasExponentDigit) {
                throw new IllegalArgumentException();
            }
        }

        if (!hasDigit) throw new IllegalArgumentException();

        double parsedNumber = Double.parseDouble(number.toString());

        if (i < value.length() && value.charAt(i) == '%') {
            parsedNumber = parsedNumber / 100;
            i++;
        }

        index[0] = i;
        return parsedNumber;
    }

    private boolean isOperatorChar(char ch) {
        return ch == '+'
                || ch == '-'
                || ch == '*'
                || ch == '/';
    }

    private String normalizeExpression(String value) {
        return value
                .replace("×", "*")
                .replace("÷", "/")
                .replace("−", "-")
                .replace(" ", "");
    }

    private void showError() {
        txtLine1.setText("");

        txtLine2.setText("Cannot divide by 0");
        txtLine2.setTextColor(Color.WHITE);
        txtLine2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 32);

        scrollLine1.post(() -> scrollLine1.scrollTo(0, 0));
        scrollToStart(scrollLine2);

        expression = "";
        currentNumber = "";
        resultShown = true;
        percentMode = false;
        percentOriginal = "";
    }

    private void animateFinalResult(String expressionText, String finalResult) {
        txtLine1.setText(expressionText);
        txtLine2.setText(finalResult);

        txtLine1.setTextColor(Color.parseColor("#8A8A8A"));
        txtLine2.setTextColor(Color.WHITE);

        txtLine1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 62);
        txtLine2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 32);

        scrollToEnd(scrollLine1);
        scrollToStart(scrollLine2);

        float finalAnswerSize = getAnswerTextSize(finalResult);

        ValueAnimator line1Anim = textSizeAnimator(txtLine1, 62f, 28f, scrollLine1, true);
        ValueAnimator line2Anim = textSizeAnimator(txtLine2, 32f, finalAnswerSize, scrollLine2, false);

        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(line1Anim, line2Anim);
        animatorSet.setDuration(300);
        animatorSet.setInterpolator(new DecelerateInterpolator());
        animatorSet.start();
    }

    private String formatResult(double value) {
        if (Double.isInfinite(value) || Double.isNaN(value)) {
            return "Number too large";
        }

        double absValue = Math.abs(value);

        if (absValue >= 10000000000.0) {
            DecimalFormat scientificFormat = new DecimalFormat("0.##########E0");
            return scientificFormat.format(value);
        }

        if (absValue > 0 && absValue < 0.000001) {
            DecimalFormat scientificFormat = new DecimalFormat("0.##########E0");
            return scientificFormat.format(value);
        }

        DecimalFormat normalFormat = new DecimalFormat("0.##########");
        return normalFormat.format(value);
    }

    private ValueAnimator textSizeAnimator(TextView textView, float fromSp, float toSp,
                                           HorizontalScrollView scrollView, boolean scrollEnd) {
        ValueAnimator animator = ValueAnimator.ofFloat(fromSp, toSp);

        animator.addUpdateListener(animation -> {
            float size = (float) animation.getAnimatedValue();
            textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);

            if (scrollEnd) {
                scrollToEnd(scrollView);
            } else {
                scrollToStart(scrollView);
            }
        });

        return animator;
    }

    private void scrollToEnd(HorizontalScrollView scrollView) {
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_RIGHT));
    }

    private void scrollToStart(HorizontalScrollView scrollView) {
        scrollView.post(() -> scrollView.scrollTo(0, 0));
    }

    private float getAnswerTextSize(String answer) {
        int length = answer.length();

        if (length <= 10) {
            return 62f;
        } else if (length <= 14) {
            return 54f;
        } else if (length <= 18) {
            return 46f;
        } else if (length <= 24) {
            return 38f;
        } else {
            return 32f;
        }
    }
}