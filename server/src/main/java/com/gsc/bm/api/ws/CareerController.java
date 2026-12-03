package com.gsc.bm.api.ws;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.career.CareerException;
import com.gsc.bm.career.CareerMatches;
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

/** CA-0f, F2: the careers (docs/api.md, «Carriere»); F3: «gioca» goes to {@link CareerMatches}. The account is always the principal's. */
@Controller
public class CareerController {

    private static final Logger LOG = LoggerFactory.getLogger(CareerController.class);
    private final CareerService careers;
    private final CareerMatches matches;
    private final ObjectMapper mapper;

    public CareerController(CareerService careers, CareerMatches matches, ObjectMapper mapper) {
        this.careers = careers;
        this.matches = matches;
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
        int revision = request.get("revision").intValue();
        JsonNode azione = request.get("azione");
        // F3: «gioca» starts the match of the screen; every other action is the run's.
        if (azione != null && "gioca".equals(azione.path("tipo").asText(null)))
            return answer(id, () -> matches.play(principal.getName(), id, revision, azione));
        return answer(id, () -> careers.act(principal.getName(), id, revision, azione));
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
