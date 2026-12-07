package pl.training.common.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import pl.training.common.annotations.Atomic;

import static pl.training.common.aop.Aop.findAnnotation;

@Aspect
@Component
@Order(AspectOrder.ATOMIC)
public class AtomicAspect {

    private final TransactionTemplate readWriteTemplate;
    private final TransactionTemplate readOnlyTemplate;

    public AtomicAspect(final PlatformTransactionManager transactionManager) {
        this.readWriteTemplate = new TransactionTemplate(transactionManager);
        this.readOnlyTemplate = new TransactionTemplate(transactionManager);
        this.readOnlyTemplate.setReadOnly(true);
    }

    @Around("@annotation(pl.training.common.annotations.Atomic) || @within(pl.training.common.annotations.Atomic)")
    public Object runInTransaction(final ProceedingJoinPoint joinPoint) throws Throwable {
        var atomic = findAnnotation(joinPoint, Atomic.class);
        var transactionTemplate = atomic.readOnly() ? readOnlyTemplate : readWriteTemplate;
        var result = new Object[1];
        var failure = new Throwable[1];
        transactionTemplate.executeWithoutResult(status -> {
            try {
                result[0] = joinPoint.proceed();
            } catch (Throwable throwable) {
                failure[0] = throwable;
                status.setRollbackOnly();
            }
        });
        if (failure[0] != null) {
            throw failure[0];
        }
        return result[0];
    }

}
