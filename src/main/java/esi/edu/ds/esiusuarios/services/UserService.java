package esi.edu.ds.esiusuarios.services;

import java.util.List;
import esi.edu.ds.esiusuarios.model.User;
import org.springframework.stereotype.Service;
import esi.edu.ds.esiusuarios.auxiliares.Manager;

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

    public String registrar(String email, String password) {
        User newUser = new User(email, password, String.valueOf(this.users.size() + 1));
        this.users.add(newUser);

        Manager.getInstance().getEmailService().sendEmail(email,
        "asunto", "Bienvenidoa a esiusuarios",
        "texto", "Bienvenido al sistema. Confirma tu registro haciendo clic en el siguiente enlace: http://localhost:8080/confirmar?token=" + newUser.getToken());

        return "Le hemos enviado un email de confirmación a " + email;
    }
}
