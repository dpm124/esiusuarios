package edu.esi.ds.esiusuarios.http;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.esi.ds.esiusuarios.services.UserService;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {

        String name = credentials.get("name");
        String password = credentials.get("password");

        if (name == null || name.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciales vacías");
        }

        if (!userService.existeUsuario(name)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Usuario no existe");
        }

        String result = this.userService.login(name, password);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciales incorrectas");
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody Map<String, String> body) {
        String email = body.get("name");
        String password = body.get("password");

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body("Credenciales incompletas. Por favor, proporcione email y contraseña.");
        }

        Map<String, Object> validation = this.userService.validatePassword(password, email);
        if (!Boolean.TRUE.equals(validation.get("strong"))) {
            return ResponseEntity.badRequest().body(validation);
        }

        String result = this.userService.registrar(email, password);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("El usuario ya existe");
        }

        return ResponseEntity.ok(result);
    }

    @PostMapping("/validar-password")
    public ResponseEntity<Map<String, Object>> validarPassword(@RequestBody Map<String, String> body) {
        String email = body.get("name");
        if (email == null || email.isBlank()) {
            email = body.get("email");
        }

        String password = body.get("password");
        if (password == null || password.isBlank()) {
            password = body.get("pwd");
        }

        return ResponseEntity.ok(userService.validatePassword(password, email));
    }

    @PostMapping("/cancelar")
    public ResponseEntity<?> cancelar(@RequestBody Map<String, String> credentials) {

        String email = credentials.get("name");
        String password = credentials.get("password");

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body("Credenciales vacías");
        }

        boolean result = this.userService.cancelarCuenta(email, password);
        if (!result) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body("Credenciales incorrectas o usuario no existe");
        }
        return ResponseEntity.ok("Cuenta cancelada exitosamente");
    }

    @PostMapping("/recuperar")
    public ResponseEntity<?> recuperar(@RequestBody Map<String, String> body) {

        String email = body.get("email");

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body("Email vacío");
        }

        return ResponseEntity.ok("Si el email existe, se ha enviado un correo de recuperación");
    }

    @PostMapping("/resetPassword")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {

        String token = body.get("token");
        String newPassword = body.get("password");

        if (token == null || token.isBlank() || newPassword == null || newPassword.isBlank()) {
            return ResponseEntity.badRequest().body("Token o nueva contraseña vacíos");
        }

        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED)
            .body("Restablecimiento de contraseña no disponible en esta versión");
    }
}
