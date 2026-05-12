package br.com.framework.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class HttpRequest {

    private String method;
    private String path;
    private Map<String, String> headers = new HashMap<>();
    private Map<String, String> pathParams = new HashMap<>();
    private String body;

    public static HttpRequest parse(BufferedReader reader) throws IOException {
        HttpRequest req = new HttpRequest();

        String requestLine = reader.readLine();
        if (requestLine == null || requestLine.isBlank()) return req;

        String[] partes = requestLine.split(" ");
        req.method = partes[0];
        req.path = partes[1];

        String headerLine;
        while (!(headerLine = reader.readLine()).isBlank()) {
            String[] header = headerLine.split(": ", 2);
            if (header.length == 2) {
                req.headers.put(header[0], header[1]);
            }
        }

        if (req.headers.containsKey("Content-Length")) {
            int length = Integer.parseInt(req.headers.get("Content-Length").trim());
            char[] buffer = new char[length];
            reader.read(buffer, 0, length);
            req.body = new String(buffer);
        }

        return req;
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getBody() {
        return body;
    }

    public void addPathParams(String chave, String valor) {
        pathParams.put(chave, valor);
    }

    public String getPathParam(String chave) {
        return pathParams.get(chave);
    }
}