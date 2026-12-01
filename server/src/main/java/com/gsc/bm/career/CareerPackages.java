package com.gsc.bm.career;

import com.gsc.bm.career.model.Pacchetto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static java.util.Collections.unmodifiableMap;

/**
 * CA-0f, F1: the career packages the server offers. They come from the jar resources under {@value #LOCATION} (pom.xml copies them from
 * tools/carriere/pacchetti, the only place they live). Read once at start: a package that cannot be read is logged and not offered,
 * and the server starts anyway. In F1 nothing asks for them yet (F2 adds the service).
 */
@Component
public class CareerPackages {

    public static final String LOCATION = "careers";
    private static final Logger LOG = LoggerFactory.getLogger(CareerPackages.class);

    private final Map<String, Pacchetto> packages;

    public CareerPackages() {
        this(risorse("classpath*:" + LOCATION + "/*.json"));
    }

    /** For tests: the packages from the given files, name → bytes, in that order. */
    public static CareerPackages da(Map<String, byte[]> files) { return new CareerPackages(files); }

    private CareerPackages(Map<String, byte[]> files) {
        Map<String, Pacchetto> out = new LinkedHashMap<>();
        for (Map.Entry<String, byte[]> f : files.entrySet()) {
            try {
                Pacchetto p = CareerPackageReader.leggi(f.getValue());
                if (out.containsKey(p.id)) LOG.error("Career package {} not offered: id {} already read", f.getKey(), p.id);
                else {
                    out.put(p.id, p);
                    LOG.info("Career package {}: {} version {}, sha256 {}", f.getKey(), p.id, p.versione, p.impronta);
                }
            } catch (CareerPackageReader.PacchettoNonValido e) {
                LOG.error("Career package {} not offered: {}", f.getKey(), e.getMessage());
            } catch (RuntimeException e) {
                LOG.error("Career package {} not offered", f.getKey(), e);
            }
        }
        this.packages = unmodifiableMap(out);
    }

    /** The packages offered, by id, in file-name order. */
    public Map<String, Pacchetto> all() { return packages; }

    public Optional<Pacchetto> get(String id) { return Optional.ofNullable(packages.get(id)); }

    private static Map<String, byte[]> risorse(String pattern) {
        Map<String, byte[]> out = new LinkedHashMap<>();
        Resource[] found;
        try {
            found = new PathMatchingResourcePatternResolver(CareerPackages.class.getClassLoader()).getResources(pattern);
        } catch (IOException e) {
            LOG.error("Career packages not readable from {}", pattern, e);
            return out;
        }
        List<Resource> sorted = new ArrayList<>(Arrays.asList(found));
        sorted.sort(Comparator.comparing(r -> String.valueOf(r.getFilename())));
        for (Resource r : sorted) {
            try (InputStream in = r.getInputStream()) {
                out.put(r.getFilename(), in.readAllBytes());
            } catch (IOException e) {
                LOG.error("Career package {} not offered: not readable", r.getFilename(), e);
            }
        }
        if (out.isEmpty()) LOG.warn("No career package under {}", pattern);
        return out;
    }
}
