package com.example.demo.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Tuần 3 — Bài 6+8: Logic kiểm tra password + message linh động
 *
 * ConstraintValidator<ValidPassword, String>:
 *   - Tham số 1: annotation áp dụng
 *   - Tham số 2: kiểu dữ liệu cần kiểm tra (String)
 *
 * Regex:
 *   (?=.*[0-9])       → ít nhất 1 chữ số
 *   (?=.*[a-z])       → ít nhất 1 chữ thường
 *   (?=.*[A-Z])       → ít nhất 1 chữ hoa
 *   (?=.*[@#$%^&+=!]) → ít nhất 1 ký tự đặc biệt
 *   .{8,}             → ít nhất 8 ký tự
 */
public class ValidPasswordValidator implements ConstraintValidator<ValidPassword, String> {

    private static final String PATTERN =
            "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).{8,}$";

    @Override
    public void initialize(ValidPassword annotation) {}

    @Override
    public boolean isValid(String password, ConstraintValidatorContext context) {
        if (password == null) return false;

        boolean valid = password.matches(PATTERN);

        // Bài 8: message linh động — chỉ rõ thiếu điều kiện nào
        if (!valid) {
            context.disableDefaultConstraintViolation();

            StringBuilder msg = new StringBuilder("Mật khẩu chưa đủ mạnh:");
            if (password.length() < 8)
                msg.append(" thiếu độ dài (min 8 ký tự);");
            if (!password.matches(".*[A-Z].*"))
                msg.append(" thiếu chữ hoa;");
            if (!password.matches(".*[0-9].*"))
                msg.append(" thiếu chữ số;");
            if (!password.matches(".*[@#$%^&+=!].*"))
                msg.append(" thiếu ký tự đặc biệt (@#$%^&+=!);");

            context.buildConstraintViolationWithTemplate(msg.toString())
                   .addConstraintViolation();
        }

        return valid;
    }
}
