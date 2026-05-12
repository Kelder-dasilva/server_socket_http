package br.com.framework.core;

public class HttpResponse {

    private final int status;
    private final String body;

    private HttpResponse(int status, String body) {
        this.status = status;
        this.body = body;
    }

    public static HttpResponse ok(String body) {
        return new HttpResponse(200, body);
    }

    public static HttpResponse created(String body) {
        return new HttpResponse(201, body);
    }

    public static HttpResponse badRequest(String body) {
        return new HttpResponse(400, body);
    }

    public static HttpResponse notFound(String body) {
        return new HttpResponse(404, body);
    }

    public String build() {
        String statusText = switch (status) {
            case 200 -> "OK";
            case 201 -> "Created";
            case 400 -> "Bad Request";
            case 404 -> "Not Found";
            default -> "Internal Server Error";
        };

        return "HTTP/1.1 " + status + " " + statusText + "\r\n"
                + "Content-Type: application/json; charset=utf-8\r\n"
                + "Content-Length: " + body.getBytes().length + "\r\n"
                + "Connection: close\r\n"
                + "\r\n"
                + body;
    }
}
