package webserver;

import controller.Controller;
import http.HttpRequest;
import http.HttpResponse;
import http.util.HttpMethod;

import java.io.IOException;
import java.util.Map;

public class RequestMapper {
    public record RequestKey(HttpMethod method, String path) {
    }

    private final Map<RequestKey, Controller> controllers;
    private final Controller fallbackController;

    // fallbackController: 매핑에 없는 요청을 처리한다 (정적 파일 → 없으면 404).
    public RequestMapper(Map<RequestKey, Controller> controllers, Controller fallbackController) {
        this.controllers = Map.copyOf(controllers);
        this.fallbackController = fallbackController;
    }

    public Controller getController(HttpMethod method, String path) {
        return controllers.getOrDefault(new RequestKey(method, path), fallbackController);
    }

    public void proceed(HttpRequest request, HttpResponse response) throws IOException {
        getController(request.getMethod(), request.getPath()).execute(request, response);
    }
}
