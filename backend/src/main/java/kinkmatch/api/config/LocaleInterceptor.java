package kinkmatch.api.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import kinkmatch.api.service.LocaleResolver;
import kinkmatch.api.service.RequestContext;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LocaleInterceptor implements HandlerInterceptor {

    private final LocaleResolver localeResolver;
    private final RequestContext requestContext;

    public LocaleInterceptor(LocaleResolver localeResolver, RequestContext requestContext) {
        this.localeResolver = localeResolver;
        this.requestContext = requestContext;
    }

    @Override
    public boolean preHandle(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler
    ) {
        String acceptLanguage = request.getHeader("Accept-Language");
        String locale = localeResolver.resolveLocaleOrDefault(acceptLanguage);
        requestContext.setLocale(locale);
        return true;
    }

    @Override
    public void afterCompletion(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull Object handler,
            Exception exception
    ) {
        requestContext.clear();
    }
}
