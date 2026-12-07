package pl.training.common.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.AnnotatedElementUtils;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Optional;

final class Aop {

    // Adnotacja z metody implementacji, a jeśli jej brak - z klasy
    static <A extends Annotation> A findAnnotation(final JoinPoint joinPoint, final Class<A> type) {
        var targetClass = joinPoint.getTarget().getClass();
        return findTargetMethod(joinPoint)
                .map(method -> AnnotatedElementUtils.findMergedAnnotation(method, type))
                .orElseGet(() -> AnnotatedElementUtils.findMergedAnnotation(targetClass, type));
    }

    static Optional<Method> findTargetMethod(final JoinPoint joinPoint) {
        var method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        try {
            return Optional.of(joinPoint.getTarget().getClass().getMethod(method.getName(), method.getParameterTypes()));
        } catch (NoSuchMethodException exception) {
            return Optional.empty();
        }
    }

    @SuppressWarnings("unchecked")
    static <P, A extends Annotation> void applyArgumentOperator(final JoinPoint joinPoint, final Class<A> annotationType,
                                                                final ArgumentOperator<P, A> argumentOperator) {
        var arguments = joinPoint.getArgs();
        findTargetMethod(joinPoint).ifPresent(method -> {
            var parametersAnnotations = method.getParameterAnnotations();
            for (int index = 0; index < arguments.length; index++) {
                var argument = (P) arguments[index];
                findAnnotation(parametersAnnotations[index], annotationType)
                        .ifPresent(annotation -> argumentOperator.apply(argument, annotation));
            }
        });
    }

    private static <A extends Annotation> Optional<A> findAnnotation(final Annotation[] annotations, final Class<A> type) {
        return Arrays.stream(annotations)
                .filter(type::isInstance)
                .map(type::cast)
                .findFirst();
    }

    @FunctionalInterface
    interface ArgumentOperator<P, A> {

        void apply(P argument, A annotation);

    }

    private Aop() {
    }

}
