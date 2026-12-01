package controller;

import http.HttpRequest;
import http.HttpResponse;

import java.io.IOException;

// GET /user/userList, GET /user/list.html 둘 다 이 컨트롤러가 처리한다.
public class ListController implements Controller {
    @Override
    public void execute(HttpRequest request, HttpResponse response) throws IOException {
        if ("true".equals(request.getCookie("logined"))) {
            response.forward("/user/list.html");
            return;
        }
        response.redirect("/user/login.html");
    }
}
