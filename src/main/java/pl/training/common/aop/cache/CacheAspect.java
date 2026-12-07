package pl.training.common.aop.cache;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import pl.training.common.annotations.Cacheable;
import pl.training.common.aop.AspectOrder;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

@Aspect
@Component
@Order(AspectOrder.CACHE)
public class CacheAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(CacheAspect.class);

    private final Map<String, Cache<Object, Object>> caches = new ConcurrentHashMap<>();
    private Function<Integer, Cache<Object, Object>> cacheSupplier = LinkedHashMapCache::new;
    private KeyGenerator keyGenerator = new CacheKeyGenerator();

    @Around("@annotation(cacheable)")
    public Object read(final ProceedingJoinPoint joinPoint, final Cacheable cacheable) throws Throwable {
        var cache = caches.computeIfAbsent(cacheable.value(), name -> cacheSupplier.apply(cacheable.size()));
        var key = keyGenerator.generate(joinPoint.getSignature(), joinPoint.getArgs());
        var cached = cache.get(key);
        if (cached.isPresent()) {
            LOGGER.info("Reading {} from cache {}", key, cacheable.value());
            return cached.get();
        }
        var result = joinPoint.proceed();
        cache.put(key, result);
        return result;
    }

    public void setCacheSupplier(final Function<Integer, Cache<Object, Object>> cacheSupplier) {
        this.cacheSupplier = cacheSupplier;
    }

    public void setKeyGenerator(final KeyGenerator keyGenerator) {
        this.keyGenerator = keyGenerator;
    }

}
