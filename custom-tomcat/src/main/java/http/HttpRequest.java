package http;

import http.util.HttpMethod;
import http.util.HttpRequestParser;
import http.util.HttpRequestParser.PathParserResult;
import http.util.HttpRequestUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Collections;
import java.util.Map;

public class HttpRequest {
    private final HttpMethod method;
    private final String path;
    private final String version;
    private final Map<String, String> headers;
    private final Map<String, String> parameters;
    private final String body;

    private HttpRequest(HttpMethod method, String path, String version,
                        Map<String, String> headers, Map<String, String> parameters, String body) {
        this.method = method;
        this.path = path;
        this.version = version;
        this.headers = Collections.unmodifiableMap(headers);
        this.parameters = Collections.unmodifiableMap(parameters);
        this.body = body;
    }

    // 8주차 HttpRequestParser로 파싱한 결과를 9주차용 객체로 감싼다.
    public static HttpRequest from(BufferedReader br) throws IOException {
        HttpRequestParser.HttpRequest parsed = HttpRequestParser.ParseRequest(br);
        HttpRequestParser.RequestLine requestLine = parsed.requestLine();
        PathParserResult pathResult = HttpRequestParser.pathParser(requestLine.path());

        HttpMethod method = requestLine.method();
        String rawParameters = method == HttpMethod.GET ? pathResult.queryString() : parsed.body();
        Map<String, String> parameters = HttpRequestUtils.parseQueryParameter(rawParameters);

        return new HttpRequest(method, pathResult.path(), requestLine.version(),
                parsed.headers(), parameters, parsed.body());
    }

    public HttpMethod getMethod() {
        return method;
    }

    // 쿼리스트링이 제거된 경로 (예: /user/signup)
    public String getPath() {
        return path;
    }

    public String getVersion() {
        return version;
    }

    public String getHeader(String key) {
        return headers.get(key);
    }

    // GET이면 쿼리스트링, 그 외에는 body에서 꺼낸 값. 없으면 null.
    public String getParameter(String key) {
        return parameters.get(key);
    }

    public Map<String, String> getParameters() {
        return parameters;
    }

    // Cookie: a=1; logined=true 형태에서 name에 해당하는 값을 꺼낸다. 없으면 null.
    public String getCookie(String name) {
        String cookieHeader = headers.get("Cookie");
        if (cookieHeader == null) return null;

        for (String cookie : cookieHeader.split(";")) {
            String[] pair = cookie.trim().split("=", 2);
            if (pair[0].equals(name)) {
                return pair.length == 2 ? pair[1] : "";
            }
        }
        return null;
    }

    public String getBody() {
        return body;
    }
}
