package com.gsc.bm.conf.http;

import org.springframework.boot.web.error.ErrorAttributeOptions;
import org.springframework.boot.web.servlet.error.DefaultErrorAttributes;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.WebRequest;

import java.util.Map;

/** DE-1a: Spring Boot 2.5+ drops the hidden error message from the body; the REST contract keeps it, empty. */
@Component
public class EmptyMessageErrorAttributes extends DefaultErrorAttributes {
    @Override
    public Map<String, Object> getErrorAttributes(WebRequest request, ErrorAttributeOptions options) {
        Map<String, Object> attributes = super.getErrorAttributes(request, options);
        attributes.putIfAbsent("message", "");
        return attributes;
    }
}
