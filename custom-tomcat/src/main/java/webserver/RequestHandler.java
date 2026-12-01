package webserver;

import http.HttpRequest;
import http.HttpResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.Socket;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RequestHandler implements Runnable {
    private static final Logger log = Logger.getLogger(RequestHandler.class.getName());

    private final Socket connection;
    private final RequestMapper requestMapper;

    public RequestHandler(Socket connection, RequestMapper requestMapper) {
        this.connection = connection;
        this.requestMapper = requestMapper;
    }

    @Override
    public void run() {
        log.log(Level.INFO, "New Client Connect! Connected IP : " + connection.getInetAddress() + ", Port : " + connection.getPort());
        try (connection;
             InputStream in = connection.getInputStream();
             OutputStream out = connection.getOutputStream()) {
            BufferedReader br = new BufferedReader(new InputStreamReader(in));

            HttpRequest request = HttpRequest.from(br);
            HttpResponse response = new HttpResponse(out);

            requestMapper.proceed(request, response);
        } catch (IOException | RuntimeException e) {
            // 지원하지 않는 메서드, 빈 연결 등으로 파싱에 실패해도 스레드가 조용히 죽지 않게 로그를 남긴다.
            log.log(Level.SEVERE, e.getMessage(), e);
        }
    }
}
