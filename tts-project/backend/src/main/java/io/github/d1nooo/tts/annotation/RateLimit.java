package io.github.d1nooo.tts.annotation;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.*;

/**
 * Annotation for rate limiting on controller methods
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /**
     * Rate limit requests per minute (default: from config)
     */
    @AliasFor("requestsPerMinute")
    int value() default 0;

    /**
     * Rate limit requests per minute
     */
    @AliasFor("value")
    int requestsPerMinute() default 0;

    /**
     * Whether to enable rate limiting for this endpoint
     */
    boolean enabled() default true;
}
