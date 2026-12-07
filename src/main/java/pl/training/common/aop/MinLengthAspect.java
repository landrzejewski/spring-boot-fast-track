package pl.training.common.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import pl.training.common.annotations.MinLength;

import static pl.training.common.aop.Aop.applyArgumentOperator;

@Aspect
@Component
public class MinLengthAspect {

    @Before("execution(* *(@pl.training.common.annotations.MinLength (*)))")
    public void validate(final JoinPoint joinPoint) {
        applyArgumentOperator(joinPoint, MinLength.class, (String argument, MinLength minLength) -> {
            if (argument == null || argument.length() < minLength.value()) {
                throw new IllegalArgumentException("Value is too short, minimum length is: " + minLength.value());
            }
        });
    }

}
