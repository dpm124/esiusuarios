package edu.esi.ds.esiusuarios.services;

import java.util.List;
import edu.esi.ds.esiusuarios.model.User;

import org.springframework.stereotype.Service;

@Service
public class UserService {
    
    private List<User> users;

    public UserService() {
        this.users = List.of(
            new User("Pepe", "pepe123", ""),
            new User("Ana", "ana123", ""));
    
    }

    public String login(String username, String password) {
        for (User user : this.users) {
            if (user.getName().equals(username) && user.getPassword().equals(password)) {
                return "Login successful";
            }
        }
        return null;
    }

    public String checkToken(String token, String sessionId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
