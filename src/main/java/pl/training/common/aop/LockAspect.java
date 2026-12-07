package pl.training.common.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pl.training.common.annotations.Lock;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

import static pl.training.common.annotations.Lock.LockType.WRITE;

@Aspect
@Component
@Order(AspectOrder.LOCK)
public class LockAspect {

    private final Map<Object, ReadWriteLock> locks = new ConcurrentHashMap<>();

    @Around("@annotation(lock)")
    public Object lock(final ProceedingJoinPoint joinPoint, final Lock lock) throws Throwable {
        var readWriteLock = locks.computeIfAbsent(joinPoint.getTarget(), target -> new ReentrantReadWriteLock());
        var targetLock = lock.value() == WRITE ? readWriteLock.writeLock() : readWriteLock.readLock();
        targetLock.lock();
        try {
            return joinPoint.proceed();
        } finally {
            targetLock.unlock();
        }
    }

}
