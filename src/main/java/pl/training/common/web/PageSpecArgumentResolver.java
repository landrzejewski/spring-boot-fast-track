package pl.training.common.web;

import org.springframework.core.MethodParameter;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import pl.training.common.PageSpec;

public class PageSpecArgumentResolver implements HandlerMethodArgumentResolver {

    static final String PAGE_INDEX = "pageIndex";
    static final String PAGE_SIZE = "pageSize";
    static final int DEFAULT_PAGE_SIZE = 10;
    static final int MAX_PAGE_SIZE = 100;

    @Override
    public boolean supportsParameter(final MethodParameter parameter) {
        return PageSpec.class.equals(parameter.getParameterType());
    }

    @Override
    public PageSpec resolveArgument(final MethodParameter parameter, final ModelAndViewContainer mavContainer,
                                    final NativeWebRequest webRequest, final WebDataBinderFactory binderFactory) throws Exception {
        var index = parse(webRequest.getParameter(PAGE_INDEX), 0);
        var size = parse(webRequest.getParameter(PAGE_SIZE), DEFAULT_PAGE_SIZE);
        if (size > MAX_PAGE_SIZE) {
            throw new ServletRequestBindingException("Page size must not exceed " + MAX_PAGE_SIZE);
        }
        try {
            return new PageSpec(index, size);
        } catch (IllegalArgumentException exception) {
            throw new ServletRequestBindingException(exception.getMessage());
        }
    }

    private int parse(final String value, final int defaultValue) throws ServletRequestBindingException {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new ServletRequestBindingException("Invalid number: " + value);
        }
    }

}
