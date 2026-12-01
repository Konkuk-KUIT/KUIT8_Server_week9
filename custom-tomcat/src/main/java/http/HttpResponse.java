package http;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpResponse {
    private static final Path WEBAPP_ROOT = Path.of("webapp").toAbsolutePath().normalize();

    private final DataOutputStream dos;
    private final Map<String, String> headers = new LinkedHashMap<>();

    public HttpResponse(OutputStream out) {
        this.dos = new DataOutputStream(out);
    }

    // forward/redirect 전에 호출해야 응답에 포함된다. (예: Set-Cookie)
    public void addHeader(String key, String value) {
        headers.put(key, value);
    }

    // webapp 폴더 아래 파일을 200으로 응답한다. path는 "/index.html"처럼 "/"로 시작한다.
    public void forward(String path) throws IOException {
        Path file = WEBAPP_ROOT.resolve(path.replaceFirst("^/+", "")).normalize();

        // "/../" 같은 경로로 webapp 밖의 파일을 읽지 못하게 막는다.
        if (!file.startsWith(WEBAPP_ROOT) || !Files.isRegularFile(file)) {
            notFound();
            return;
        }

        byte[] body = Files.readAllBytes(file);
        headers.put("Content-Type", contentType(path));
        headers.put("Content-Length", String.valueOf(body.length));
        writeResponse(200, "OK", body);
    }

    // 302로 location에 다시 요청하게 한다.
    public void redirect(String location) throws IOException {
        headers.put("Location", location);
        headers.put("Content-Length", "0");
        writeResponse(302, "Found", new byte[0]);
    }

    private void notFound() throws IOException {
        byte[] body = "404 Not Found".getBytes(StandardCharsets.UTF_8);
        headers.put("Content-Type", "text/plain; charset=utf-8");
        headers.put("Content-Length", String.valueOf(body.length));
        writeResponse(404, "Not Found", body);
    }

    private void writeResponse(int statusCode, String reasonPhrase, byte[] body) throws IOException {
        dos.writeBytes("HTTP/1.1 " + statusCode + " " + reasonPhrase + "\r\n");
        for (Map.Entry<String, String> header : headers.entrySet()) {
            dos.writeBytes(header.getKey() + ": " + header.getValue() + "\r\n");
        }
        dos.writeBytes("\r\n");
        dos.write(body, 0, body.length);
        dos.flush();
    }

    private String contentType(String path) {
        if (path.endsWith(".css")) return "text/css; charset=utf-8";
        if (path.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
        if (path.endsWith(".ico")) return "image/x-icon";
        return "text/html; charset=utf-8";
    }
}
