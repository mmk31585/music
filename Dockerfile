# syntax=docker/dockerfile:1.7
# Root image builds the backend API (see docker-compose.yml for full stack)
FROM golang:1.25.9-alpine AS builder
ARG GOPROXY=https://proxy.golang.org
ENV GOPROXY=$GOPROXY

WORKDIR /src
COPY backend/go.mod backend/go.sum ./
RUN --mount=type=cache,target=/go/pkg/mod \
    go mod download

COPY backend/ .
RUN --mount=type=cache,target=/go/pkg/mod \
    --mount=type=cache,target=/root/.cache/go-build \
    CGO_ENABLED=0 go build -ldflags="-s -w" -o /out/api ./cmd/api

FROM alpine:3.23
RUN apk add --no-cache ca-certificates tzdata curl \
    && adduser -D -u 1001 appuser
WORKDIR /app
COPY --from=builder /out/api ./api
COPY --from=builder /src/migrations ./migrations
RUN mkdir -p /app/uploads && chown -R appuser:appuser /app
USER appuser
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=10s --retries=3 \
  CMD curl -sf http://localhost:8080/api/v1/health || exit 1
ENTRYPOINT ["./api"]
