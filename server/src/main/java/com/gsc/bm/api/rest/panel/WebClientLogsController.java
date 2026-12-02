package com.gsc.bm.api.rest.panel;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gsc.bm.repo.external.GameLogRecord;
import com.gsc.bm.repo.external.WebClientLogRecord;
import com.gsc.bm.repo.external.WebClientLogRepository;
import com.gsc.bm.service.session.GameLoggingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@RestController
@RequestMapping("rest/v1/logs/client/web")
public class WebClientLogsController {

    private final Environment env;
    private final WebClientLogRepository repo;
    private final long maxRows;

    @Autowired
    public WebClientLogsController(Environment env, WebClientLogRepository repo,
                                   @Value("${app.client-log.max-rows:10000}") long maxRows) {
        this.env = env;
        this.repo = repo;
        this.maxRows = maxRows;
    }

    /** Anonymous: the body (ClientLogBodyLimit) and the rows are limited instead (DE-1b). */
    @PostMapping(value = "/")
    public void saveLogs(@RequestBody JsonNode logObj) {
        if (Objects.equals(env.getProperty("log.db"), "N"))
            return;

        StringJoiner sessionInfo = new StringJoiner(",");
        Iterator<JsonNode> additional = logObj.at("/additional").elements();
        while (additional.hasNext())
            sessionInfo.add(additional.next().textValue());

        boolean saved = repo.saveWithin(new WebClientLogRecord(
                logObj.at("/timestamp").asText(),
                sessionInfo.toString(),
                logObj.at("/message").asText()
        ), maxRows);
        if (!saved) { throw new ResponseStatusException(HttpStatus.INSUFFICIENT_STORAGE); }
    }

    @GetMapping(value = "/qty", produces = MediaType.APPLICATION_JSON_VALUE)
    public long getLogQty() {
        return repo.count();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping(value = "/drain", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public byte[] drainLogs() throws JsonProcessingException {
        List<WebClientLogRecord> logs = new ArrayList<>((int) repo.count());
        Iterable<WebClientLogRecord> records = repo.findAll();
        records.forEach(logs::add);
        return new ObjectMapper().writeValueAsBytes(logs);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping(value = "/delete")
    public boolean cleanLogs() {
        Iterable<WebClientLogRecord> records = repo.findAll();
        repo.deleteAll(records);
        return true;
    }
}
