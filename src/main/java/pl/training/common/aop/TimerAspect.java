package pl.training.common.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import pl.training.common.annotations.Timer;

import java.util.concurrent.TimeUnit;

import static pl.training.common.aop.Aop.findAnnotation;

// @Order(AspectOrder.TIMER)
@Aspect
@Component
public class TimerAspect implements Ordered {

    private static final Logger LOGGER = LoggerFactory.getLogger(TimerAspect.class);

    @Around("@annotation(pl.training.common.annotations.Timer) || @within(pl.training.common.annotations.Timer)")
    public Object measure(final ProceedingJoinPoint joinPoint) throws Throwable {
        var unit = findAnnotation(joinPoint, Timer.class).unit();
        var start = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            var duration = unit.convert(System.nanoTime() - start, TimeUnit.NANOSECONDS);
            LOGGER.info("{} took {} {}", joinPoint.getSignature().toShortString(), duration, unit.name().toLowerCase());
        }
    }

    @Override
    public int getOrder() {
        return AspectOrder.TIMER;
    }

}
