# DE-1d: Caddy con il client statico. Contesto: la radice del repository (web.Dockerfile.dockerignore).
# Etichetta e impronta (indice multi-architettura, arm64 compresa) letti dal registro pubblico il 2 dicembre 2026.
FROM node:24.13.0-bookworm-slim@sha256:4660b1ca8b28d6d1906fd644abe34b2ed81d15434d26d845ef0aced307cf4b6f AS build
WORKDIR /src/client-web
RUN test "$(node -v)" = v24.13.0 && test "$(npm -v)" = 11.6.2
COPY client-web/package.json client-web/package-lock.json ./
RUN --mount=type=cache,id=bm-npm,target=/root/.npm npm ci --no-audit --no-fund
COPY client-web ./
# Ciò che il client importa fuori da client-web: testi in docs, tipi e dati delle carriere in tools/carriere.
COPY docs /src/docs
COPY tools/carriere /src/tools/carriere
# Contratto con DE-1c: registrazione nascosta. BM_CAREERS resta assente (DC12, DC17).
ENV BM_SIGNUP=0
RUN test -z "${BM_CAREERS:-}" && npm run build

FROM caddy:2.11.9-alpine@sha256:003a97808e781aa9f7e75cc2f43d34d461099031faf5e20faefb9f61126836f0
COPY deploy/Caddyfile /etc/caddy/Caddyfile
COPY --from=build /src/client-web/dist /srv
# wget di busybox è nell'immagine. Prova insieme Caddy, la riscrittura e il server.
HEALTHCHECK --interval=10s --timeout=5s --start-period=15s --retries=3 \
  CMD ["wget", "-q", "-T", "4", "-O", "/dev/null", "http://127.0.0.1:8081/ws/info"]
