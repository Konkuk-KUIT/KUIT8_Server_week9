package webserver;

import controller.LoginController;
import db.MemoryUserRepository;
import http.HttpRequest;
import http.HttpResponse;
import http.util.HttpMethod;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// WebServer와 같은 매핑을 쓴다. 정적 파일은 Gradle 작업 디렉터리(custom-tomcat) 기준 webapp에서 읽는다.
class RequestMapperTest {
    private final RequestMapper requestMapper = WebServer.createRequestMapper(MemoryUserRepository.getInstance());

    @Test
    @DisplayName("매핑에 있는 요청(POST /user/login)은 LoginController가 선택된다")
    void selectsMappedController() {
        assertInstanceOf(LoginController.class, requestMapper.getController(HttpMethod.POST, "/user/login"));
    }

    @Test
    @DisplayName("매핑에 없는 정적 파일(GET /css/styles.css)은 파일 내용과 text/css로 응답된다")
    void respondsStaticFile() throws IOException {
        byte[] expected = Files.readAllBytes(Path.of("webapp", "css", "styles.css"));

        byte[] raw = proceed("GET /css/styles.css HTTP/1.1\r\nHost: localhost\r\n\r\n");
        String wire = new String(raw, StandardCharsets.ISO_8859_1);
        List<String> headers = headerLines(wire);

        assertEquals("HTTP/1.1 200 OK", headers.getFirst());
        assertTrue(headers.contains("Content-Type: text/css; charset=utf-8"));
        assertTrue(headers.contains("Content-Length: " + expected.length));
        assertArrayEquals(expected, body(raw, wire));
    }

    @Test
    @DisplayName("매핑에도 없고 파일도 없는 경로는 404가 응답된다")
    void respondsNotFound() throws IOException {
        String wire = asString(proceed("GET /no/such/page.html HTTP/1.1\r\nHost: localhost\r\n\r\n"));

        assertEquals("HTTP/1.1 404 Not Found", headerLines(wire).getFirst());
    }

    @Test
    @DisplayName("webapp 밖을 가리키는 경로는 404가 응답된다")
    void rejectsPathTraversal() throws IOException {
        String wire = asString(proceed("GET /../build.gradle HTTP/1.1\r\nHost: localhost\r\n\r\n"));

        assertEquals("HTTP/1.1 404 Not Found", headerLines(wire).getFirst());
    }

    @Test
    @DisplayName("쿠키 없이 GET /user/list.html을 요청하면 /user/login.html로 302가 응답된다")
    void redirectsListWithoutLogin() throws IOException {
        List<String> headers = headerLines(asString(proceed("GET /user/list.html HTTP/1.1\r\nHost: localhost\r\n\r\n")));

        assertTrue(headers.getFirst().startsWith("HTTP/1.1 302"));
        assertTrue(headers.contains("Location: /user/login.html"));
    }

    @Test
    @DisplayName("logined=true 쿠키가 있으면 GET /user/userList에 목록 화면이 응답된다")
    void respondsListWithLogin() throws IOException {
        List<String> headers = headerLines(asString(proceed(
                "GET /user/userList HTTP/1.1\r\nHost: localhost\r\nCookie: theme=dark; logined=true\r\n\r\n")));

        assertEquals("HTTP/1.1 200 OK", headers.getFirst());
    }

    @Test
    @DisplayName("회원가입 후 같은 정보로 로그인하면 쿠키와 함께 /index.html로 302가 응답된다")
    void signUpThenLogin() throws IOException {
        String userId = "mapper-test-" + System.nanoTime();
        String form = "userId=" + userId + "&password=pw&name=tester&email=t%40example.com";
        List<String> signUp = headerLines(asString(proceed(post("/user/signup", form))));
        assertTrue(signUp.contains("Location: /index.html"));

        List<String> login = headerLines(asString(proceed(post("/user/login", "userId=" + userId + "&password=pw"))));
        assertTrue(login.contains("Set-Cookie: logined=true; Path=/"));
        assertTrue(login.contains("Location: /index.html"));

        List<String> failed = headerLines(asString(proceed(post("/user/login", "userId=" + userId + "&password=wrong"))));
        assertTrue(failed.contains("Location: /user/login_failed.html"));
    }

    private byte[] proceed(String rawRequest) throws IOException {
        HttpRequest request = HttpRequest.from(new BufferedReader(new StringReader(rawRequest)));
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        requestMapper.proceed(request, new HttpResponse(out));
        return out.toByteArray();
    }

    private static String post(String path, String body) {
        return "POST " + path + " HTTP/1.1\r\n"
                + "Host: localhost\r\n"
                + "Content-Type: application/x-www-form-urlencoded\r\n"
                + "Content-Length: " + body.length() + "\r\n\r\n"
                + body;
    }

    private static String asString(byte[] raw) {
        return new String(raw, StandardCharsets.ISO_8859_1);
    }

    private static List<String> headerLines(String wire) {
        return Arrays.asList(wire.substring(0, wire.indexOf("\r\n\r\n")).split("\r\n"));
    }

    private static byte[] body(byte[] raw, String wire) {
        int start = wire.indexOf("\r\n\r\n") + 4;
        return Arrays.copyOfRange(raw, start, raw.length);
    }
}
