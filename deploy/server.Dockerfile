# DE-1d: il server. Contesto: la radice del repository (elenco dei file ammessi in server.Dockerfile.dockerignore).
# Etichetta e impronta (indice multi-architettura, arm64 compresa) letti dal registro pubblico il 2 dicembre 2026.
FROM maven:3.6.3-jdk-11-slim@sha256:f20d0ce5e56b53258735976084786d4133946c1755b53f8c5572b34b51a3cc3c AS maven

FROM eclipse-temurin:11.0.33.1_1-jdk-noble@sha256:d0b4047042efa7312042c789534c99ba52c493fc729cb7dc303d8173316f8b75 AS build
# Solo Maven 3.6.3: il JDK di quell'immagine è il vecchio 11.0.10.
COPY --from=maven /usr/share/maven /usr/share/maven
WORKDIR /src/server
COPY server/pom.xml ./
COPY server/src/main src/main
# Risorse che pom.xml copia nel jar (../docs, ../tools/carriere/pacchetti e, da CA-0f F3, ../tools/carriere/cast.json).
COPY docs /src/docs
COPY tools/carriere/pacchetti /src/tools/carriere/pacchetti
COPY tools/carriere/cast.json /src/tools/carriere/cast.json
RUN --mount=type=cache,id=bm-m2,target=/root/.m2 \
    /usr/share/maven/bin/mvn -B -ntp -Dmaven.test.skip=true package

FROM eclipse-temurin:11.0.33.1_1-jre-noble@sha256:da2beedfcb6fddc2bddb6b34acdcda398ecd462171a7129e39dd6377a6668c61
# Utente del server anche fuori dal container (deploy/lib.sh, BM_UID): i file SQLite hanno un solo proprietario.
RUN groupadd --gid 10001 bm && useradd --uid 10001 --gid 10001 --no-create-home --shell /usr/sbin/nologin bm
COPY --from=build /src/server/target/bm-server-0.0.1-SNAPSHOT.jar /app/bm-server-0.0.1-SNAPSHOT.jar
USER 10001:10001
WORKDIR /app
EXPOSE 8080
# bash e grep sono nell'immagine: nessuno strumento aggiunto.
HEALTHCHECK --interval=10s --timeout=5s --start-period=90s --retries=3 \
  CMD ["bash", "-c", "exec 3<>/dev/tcp/127.0.0.1/8080 && printf 'GET /api/ws/v1/info HTTP/1.0\\r\\nHost: 127.0.0.1\\r\\n\\r\\n' >&3 && IFS= read -r -t 4 riga <&3 && [[ $riga == 'HTTP/1.'?' 200'* ]]"]
ENTRYPOINT ["java", "-Xmx1g", "-Dfile.encoding=UTF-8", "-jar", "/app/bm-server-0.0.1-SNAPSHOT.jar", "--spring.profiles.active=online"]
