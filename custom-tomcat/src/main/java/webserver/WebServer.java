package webserver;

import controller.Controller;
import controller.HomeController;
import controller.ListController;
import controller.LoginController;
import controller.SignUpController;
import controller.StaticFileController;
import db.MemoryUserRepository;
import db.Repository;
import http.util.HttpMethod;
import webserver.RequestMapper.RequestKey;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

public class WebServer {
    private static final int DEFAULT_PORT = 8080;
    private static final int DEFAULT_THREAD_NUM = 50;
    private static final Logger log = Logger.getLogger(WebServer.class.getName());

    public static void main(String[] args) throws IOException {
        int port = DEFAULT_PORT;
        ExecutorService service = Executors.newFixedThreadPool(DEFAULT_THREAD_NUM);

        if (args.length != 0) {
            port = Integer.parseInt(args[0]);
        }

        // 저장소·컨트롤러·매퍼를 서버 시작 시 한 번만 만들고 모든 요청이 공유한다.
        RequestMapper requestMapper = createRequestMapper(MemoryUserRepository.getInstance());

        // TCP 환영 소켓
        try (ServerSocket welcomeSocket = new ServerSocket(port)) {

            // 연결 소켓
            Socket connection;
            while ((connection = welcomeSocket.accept()) != null) {
                // 스레드에 작업 전달
                service.submit(new RequestHandler(connection, requestMapper));
            }
        }
    }

    // 객체 생성과 연결을 한곳에 모은다. 테스트도 같은 매핑을 쓰도록 이 메서드를 호출한다.
    static RequestMapper createRequestMapper(Repository repository) {
        ListController listController = new ListController();

        Map<RequestKey, Controller> controllers = Map.of(
                new RequestKey(HttpMethod.GET, "/"), new HomeController(),
                new RequestKey(HttpMethod.POST, "/user/signup"), new SignUpController(repository),
                new RequestKey(HttpMethod.POST, "/user/login"), new LoginController(repository),
                new RequestKey(HttpMethod.GET, "/user/userList"), listController,
                new RequestKey(HttpMethod.GET, "/user/list.html"), listController
        );
        return new RequestMapper(controllers, new StaticFileController());
    }
}
