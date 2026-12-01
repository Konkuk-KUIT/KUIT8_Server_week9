package controller;

import http.HttpRequest;
import http.HttpResponse;

import java.io.IOException;

// 매핑에 없는 요청을 받는다. 파일이 있으면 200, 없으면 HttpResponse가 404를 보낸다.
public class StaticFileController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws IOException {
        response.forward(request.getPath());
    }
}
