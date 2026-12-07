package pl.training.security;

import org.springframework.context.MessageSource;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Locale;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SecurityExceptionHandler {

    private final MessageSource messageSource;

    public SecurityExceptionHandler(final MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail onAccessDenied(final AccessDeniedException exception, final Locale locale) {
        var detail = messageSource.getMessage("AccessDeniedException", null, "Access denied", locale);
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, detail);
    }

}
