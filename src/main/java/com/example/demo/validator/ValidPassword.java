package com.example.demo.validator;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

/**
 * Tuần 3 — Bài 6: Custom Validator Annotation
 *
 * Kiểm tra password đủ mạnh:
 *   - Ít nhất 8 ký tự
 *   - Ít nhất 1 chữ hoa
 *   - Ít nhất 1 chữ số
 *   - Ít nhất 1 ký tự đặc biệt (@#$%^&+=!)
 */
@Target({ ElementType.FIELD, ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidPasswordValidator.class)
@Documented
public @interface ValidPassword {
    String message() default "Mật khẩu phải có ít nhất 8 ký tự, 1 chữ hoa, 1 chữ số và 1 ký tự đặc biệt (@#$%^&+=!)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
