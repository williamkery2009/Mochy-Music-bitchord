FROM golang:1.27-bookworm AS build
WORKDIR /src
COPY go.mod go.sum chat.go mixed_test.go ./
RUN go test -count=1 ./... && CGO_ENABLED=0 go build -trimpath -o /chat .
FROM debian:bookworm-slim
COPY --from=build /chat /chat
USER 65532:65532
ENTRYPOINT ["/chat"]
