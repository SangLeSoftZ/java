package com.example.demo.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * Tuần 3 — Bài 7: Kiểm tra chéo 2 field — đặt ở cấp CLASS
 *
 * Tại sao đặt ở cấp TYPE thay vì FIELD?
 * Vì cần truy cập cả 2 field password + confirmPassword cùng lúc —
 * annotation cấp field chỉ thấy được 1 field tại 1 thời điểm.
 */
@Target({ ElementType.TYPE })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PasswordMatchesValidator.class)
@Documented
public @interface PasswordMatches {
    String message() default "Mật khẩu xác nhận không khớp";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
