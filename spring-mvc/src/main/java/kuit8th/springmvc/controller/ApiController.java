package kuit8th.springmvc.controller;

import kuit8th.springmvc.model.User;
import kuit8th.springmvc.repository.Repository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class ApiController {

    private final Repository repository;

    public ApiController(Repository repository){
        this.repository = repository;
    }

    @GetMapping
    public ResponseEntity<List<String>> users(
            @CookieValue(name = "logined", required = false) String logined
    ) {
        // 1) logined가 "true"가 아니면 401
        if(!"true".equals(logined)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        // 2) 맞으면 repository.findAll()에서 이름만 뽑아 200
        return ResponseEntity.ok(repository.findAll().stream().map(User::getName).toList());
    }
}
