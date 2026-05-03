package edu.esi.ds.esiusuarios.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import edu.esi.ds.esiusuarios.model.User;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final List<User> users;

    public UserService() {
        this.users = new ArrayList<>(List.of(
            new User("Pepe", "pepe123", ""),
            new User("Ana", "ana123", "")));
    }

    public synchronized boolean existeUsuario(String email) {
        return findByEmail(email).isPresent();
    }

    public synchronized String login(String username, String password) {
        Optional<User> user = findByEmail(username);
        if (user.isEmpty()) {
            return null;
        }
        if (!user.get().getPassword().equals(password)) {
            return null;
        }
        return "Login successful";
    }

    public synchronized String registrar(String email, String password) {
        if (findByEmail(email).isPresent()) {
            return null;
        }

        this.users.add(new User(email, password, ""));
        return "Le hemos enviado un email de confirmación a " + email;
    }

    public synchronized Map<String, Object> validatePassword(String password, String email) {
        int score = 0;
        List<String> suggestions = new ArrayList<>();
        String warning;

        if (password == null || password.isBlank()) {
            warning = "La contraseña no puede estar vacía";
            suggestions.add("Introduce una contraseña");
        } else if (password.length() < 6) {
            warning = "Demasiado corta";
            suggestions.add("Añade más caracteres");
        } else {
            score = 1;
            if (password.length() >= 8) {
                score++;
            } else {
                suggestions.add("Usa al menos 8 caracteres");
            }

            if (password.chars().anyMatch(Character::isUpperCase)) {
                score++;
            } else {
                suggestions.add("Añade mayúsculas");
            }

            if (password.chars().anyMatch(Character::isDigit)) {
                score++;
            } else {
                suggestions.add("Añade números");
            }

            if (password.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch))) {
                score++;
            } else {
                suggestions.add("Añade caracteres especiales");
            }

            warning = score >= 4 ? "Contraseña fuerte" : "Añade variedad de caracteres";
        }

        Map<String, Object> result = new HashMap<>();
        result.put("strong", score >= 4);
        result.put("score", Math.min(score, 4));
        result.put("warning", warning);
        result.put("suggestions", suggestions);
        return result;
    }

    public synchronized boolean cancelarCuenta(String email, String password) {
        Optional<User> user = findByEmail(email);
        if (user.isEmpty() || !user.get().getPassword().equals(password)) {
            return false;
        }
        this.users.remove(user.get());
        return true;
    }

    public String checkToken(String token, String sessionId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    private Optional<User> findByEmail(String email) {
        return this.users.stream()
            .filter(user -> user.getName().equals(email))
            .findFirst();
    }
}
