package com.example.demo.validator;

import com.example.demo.dto.RegisterRequest;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Tuần 3 — Bài 7: So sánh password và confirmPassword
 *
 * ConstraintValidator<PasswordMatches, RegisterRequest>:
 *   - Tham số 2 là RegisterRequest (toàn bộ DTO)
 *   → có thể truy cập TẤT CẢ field của DTO cùng lúc
 */
public class PasswordMatchesValidator
        implements ConstraintValidator<PasswordMatches, RegisterRequest> {

    @Override
    public void initialize(PasswordMatches annotation) {}

    @Override
    public boolean isValid(RegisterRequest dto, ConstraintValidatorContext context) {
        if (dto.getPassword() == null || dto.getConfirmPassword() == null) return false;

        boolean khop = dto.getPassword().equals(dto.getConfirmPassword());

        if (!khop) {
            // Gắn lỗi vào đúng field confirmPassword — Flutter biết field nào sai
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Mật khẩu xác nhận không khớp")
                   .addPropertyNode("confirmPassword")
                   .addConstraintViolation();
        }

        return khop;
    }
}
