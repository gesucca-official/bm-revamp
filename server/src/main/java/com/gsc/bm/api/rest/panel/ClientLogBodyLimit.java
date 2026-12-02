package com.gsc.bm.api.rest.panel;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.RequestBodyAdviceAdapter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;

/** DE-1b: a client log over the limit is refused with 413. The bytes are counted as they are read, whatever Content-Length says. */
@ControllerAdvice(assignableTypes = WebClientLogsController.class)
public class ClientLogBodyLimit extends RequestBodyAdviceAdapter {
    private final int maxBytes;

    public ClientLogBodyLimit(@Value("${app.client-log.max-bytes:2048}") int maxBytes) { this.maxBytes = maxBytes; }

    @Override
    public boolean supports(MethodParameter parameter, Type type, Class<? extends HttpMessageConverter<?>> converter) { return true; }

    @Override
    public HttpInputMessage beforeBodyRead(HttpInputMessage message, MethodParameter parameter, Type type,
                                           Class<? extends HttpMessageConverter<?>> converter) throws IOException {
        byte[] body = message.getBody().readNBytes(maxBytes + 1);
        if (body.length > maxBytes) { throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE); }
        return new HttpInputMessage() {
            @Override public InputStream getBody() { return new ByteArrayInputStream(body); }
            @Override public HttpHeaders getHeaders() { return message.getHeaders(); }
        };
    }
}
