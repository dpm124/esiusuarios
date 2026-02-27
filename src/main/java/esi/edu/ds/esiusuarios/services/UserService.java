package esi.edu.ds.esiusuarios.services;

import java.util.List;
import esi.edu.ds.esiusuarios.model.User;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private List<User> users;

    public UserService() {
        // Initialize the list of users
        this.users = List.of(
                new User("Pepe", "pepe123", ""),
                new User("Ana", "ana123", ""));
    }

    public String login(String name, String password) {
        for (User user : users) {
            if (user.getName().equals(name) && user.getPassword().equals(password)) {
                return "Login successful";
            }
        }
        return null;
    }

    public String checkToken(String token, String sessionId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
