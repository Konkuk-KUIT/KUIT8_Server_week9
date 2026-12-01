package kuit8th.springmvc.repository;

import kuit8th.springmvc.model.User;
import java.util.Collection;

@org.springframework.stereotype.Repository
public interface Repository {
    void addUser(User user);
    User findUserById(String id);
    Collection<User> findAll();
}