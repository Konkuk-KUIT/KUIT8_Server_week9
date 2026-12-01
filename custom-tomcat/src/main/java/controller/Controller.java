package controller;

import http.HttpRequest;
import http.HttpResponse;

import java.io.IOException;

// 컨트롤러는 여러 스레드가 공유하므로, 요청마다 달라지는 값을 필드에 저장하지 않는다.
public interface Controller {
    void execute(HttpRequest request, HttpResponse response) throws IOException;
}
