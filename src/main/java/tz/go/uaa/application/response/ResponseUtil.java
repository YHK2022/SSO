package tz.go.uaa.application.response;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResponseUtil {

    private final MessageSource messageSource;

    private final Validator validator;

    public String getMessage(String messageKey, Object... args) {
        try {
            Locale locale = LocaleContextHolder.getLocale();
            return messageSource.getMessage(messageKey, args, locale);
        } catch (Exception e) {
            log.error("Error occurred while getting message with key : {}. Returning the specified key as the message", e.getMessage());
            return messageKey;
        }
    }

    public <T> Response<T> success(T data, String messageKey, Object... args) {
        String message = getMessage(messageKey, args);
        return new Response<>(true, ResponseCode.SUCCESS, message, data);
    }

    public <T> Response<T> success(T data) {
        return success(data, MessageLabel.SUCCESS);
    }

    public <T> Response<T> error(String messageKey, Object... args) {
        return failure(ResponseCode.ERROR, messageKey, args);
    }

    public <T> Response<T> exception() {
        String message = getMessage(MessageLabel.EXCEPTION);
        return new Response<>(false, ResponseCode.FAILURE, message, null);
    }

    public  <T> Response<T> validationError(String messageKey, Object... args) {
        String message = getMessage(messageKey, args);
        return new Response<>(false, ResponseCode.VALIDATION_ERROR, message, null);
    }

    public  <T> Response<T> failure(Integer code, String messageKey, Object... args) {
        String message = getMessage(messageKey, args);
        return new Response<>(false, code, message, null);
    }

    public  <T> Response<T> notFound(String messageKey, Object... args) {
        String message = getMessage(messageKey, args);
        return new Response<>(false, ResponseCode.NO_RECORD_FOUND, message, null);
    }

    public <T> Response<T> handleGatewayErrorResponse(Response<?> response) {
        return new Response<>(response.getStatus(), response.getCode(), response.getMessage(), null, response.getErrors());
    }

    public <T> Response<T> validationErrors(Map<String, Object> errors) {
        return new Response<>(errors);
    }

    public <T> Response<T> validationErrors(BindingResult bindingResult) {
        StringBuilder messageBuilder = new StringBuilder();
        int index = 0;
        for (FieldError fieldError : bindingResult.getFieldErrors()) {
            if (index > 0) {
                messageBuilder.append(", ");
            }
            messageBuilder.append(fieldError.getField())
                    .append(": ")
                    .append(Optional.ofNullable(fieldError.getDefaultMessage()).orElse("Invalid value"));
            index++;
        }
        String message = messageBuilder.toString();
        return new Response<>(false, ResponseCode.VALIDATION_ERROR, message, null);
    }

    public ObjectError getValidationMessage(String name, String errorLabel, Object... args) {
        String message = getMessage(errorLabel, args);
        return new ObjectError(name, message);
    }

    public <T> String validatePayload(T validationContent) {
        String errrMessage;
        Set<ConstraintViolation<T>> violations = validator.validate(validationContent);

        if (!violations.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            int index = 0;
            for (ConstraintViolation<T> constraintViolation : violations) {
                if (index > 0) {
                    sb.append("\n").append(constraintViolation.getPropertyPath()+": "+constraintViolation.getMessage());
                } else {
                    sb.append(constraintViolation.getPropertyPath()+":"+constraintViolation.getMessage());
                }
                index++;
            }
            errrMessage = sb.toString();

            return errrMessage;
        }

        return null;
    }
}
