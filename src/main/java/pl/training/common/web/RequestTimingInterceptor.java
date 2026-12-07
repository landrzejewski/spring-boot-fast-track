package pl.training.common.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

public class RequestTimingInterceptor implements HandlerInterceptor {

    private static final Logger LOGGER = LoggerFactory.getLogger(RequestTimingInterceptor.class);
    private static final String START_TIME = RequestTimingInterceptor.class.getName() + ".startTime";

    @Override
    public boolean preHandle(final HttpServletRequest request, final HttpServletResponse response, final Object handler) {
        request.setAttribute(START_TIME, System.nanoTime());
        return true;
    }

    @Override
    public void afterCompletion(final HttpServletRequest request, final HttpServletResponse response, final Object handler, final Exception exception) {
        if (request.getAttribute(START_TIME) instanceof Long startTime) {
            var handlerName = handler instanceof HandlerMethod method ? method.getShortLogMessage() : String.valueOf(handler);
            LOGGER.info("{} {} -> {} in {} ms ({})", request.getMethod(), request.getRequestURI(), response.getStatus(),
                    (System.nanoTime() - startTime) / 1_000_000, handlerName);
        }
    }

}
