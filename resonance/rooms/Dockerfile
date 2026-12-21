FROM golang:1.27-bookworm AS build
WORKDIR /src
COPY server.patch mixed_test.go prepare.sh /kit/
RUN bash /kit/prepare.sh && cd backend && go test -count=1 -run '^TestMixedRoom$' . && CGO_ENABLED=0 go build -trimpath -o /party .
FROM debian:bookworm-slim
COPY --from=build /party /party
USER 65532:65532
CMD ["sh","-c","export JAM_PUBLIC_ORIGIN=${JAM_PUBLIC_ORIGIN:-$RENDER_EXTERNAL_URL}; exec /party"]
