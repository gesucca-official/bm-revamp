package com.gsc.bm.api.ws;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.career.CareerException;
import com.gsc.bm.career.CareerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.io.IOException;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** CA-0f, F2: the careers (docs/api.md, «Carriere»). The account is always the principal's. */
@Controller
public class CareerController {

    private static final Logger LOG = LoggerFactory.getLogger(CareerController.class);
    private final CareerService careers;
    private final ObjectMapper mapper;

    public CareerController(CareerService careers, ObjectMapper mapper) {
        this.careers = careers;
        this.mapper = mapper;
    }

    @MessageMapping("/career/list")
    @SendToUser("/queue/career/list")
    public List<CareerService.Voce> list() { return careers.list(); }

    @MessageMapping("/career/{id}/open")
    @SendToUser("/queue/career/state")
    public Object open(@DestinationVariable String id, Principal principal) {
        return answer(id, () -> careers.open(principal.getName(), id));
    }

    @MessageMapping("/career/{id}/act")
    @SendToUser("/queue/career/state")
    public Object act(@DestinationVariable String id, @Payload(required = false) byte[] body, Principal principal) {
        JsonNode request = parse(body);
        if (!request.path("revision").isInt()) return error(id, CareerException.Codice.RICHIESTA.codice, "manca «revision»");
        return answer(id, () -> careers.act(principal.getName(), id, request.get("revision").intValue(), request.get("azione")));
    }

    /** A body that is not JSON reads as one without its fields. */
    private JsonNode parse(byte[] body) {
        try {
            return body == null ? mapper.createObjectNode() : mapper.readTree(body);
        } catch (IOException e) {
            return mapper.createObjectNode();
        }
    }

    private static Object answer(String id, Supplier<Object> request) {
        try {
            return request.get();
        } catch (CareerException e) {
            return error(id, e.codice.codice, e.getMessage());
        } catch (RuntimeException e) {
            LOG.error("Career {}", id, e);
            return error(id, "errore", "carriera non leggibile in questo momento");
        }
    }

    private static Object error(String id, String code, String reason) {
        return Map.of("carriera", id, "errore", Map.of("codice", code, "motivo", reason));
    }
}
