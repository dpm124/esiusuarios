package edu.esi.ds.esiusuarios.http;

import java.util.Map;
import jakarta.annotation.PostConstruct; // Importante para el init

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.esi.ds.esiusuarios.dto.DtoRespuestaValidacionPasswd;
import edu.esi.ds.esiusuarios.services.UserService;
import edu.esi.ds.esiusuarios.services.EmailServiceGmail; // Tu implementación real
import edu.esi.ds.esiusuarios.auxiliares.Manager; // Ajusta el paquete según tu proyecto

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    // Inyectamos el servicio real gestionado por Spring (tiene los @Value cargados)
    @Autowired
    private EmailServiceGmail emailServiceReal;

    /**
     * Este método se ejecuta automáticamente al arrancar el microservicio.
     * Vincula el Manager (Singleton manual) con el servicio de email de Spring.
     */
    @PostConstruct
    public void init() {
        Manager.getInstance().setEmailService(emailServiceReal);
        System.out.println("[SISTEMA] Puente establecido: Manager vinculado a EmailServiceGmail.");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String name = value(credentials, "name", "email");
        String password = value(credentials, "pwd", "password");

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
        String email = value(body, "name", "email");
        String password = value(body, "pwd", "password");

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body("Credenciales incompletas. Por favor, proporcione email y contraseña.");
        }

        DtoRespuestaValidacionPasswd validation = this.userService.validatePassword(password, email);
        if (!validation.strong()) {
            return ResponseEntity.badRequest().body(validation);
        }

        String result = this.userService.registrar(email, password);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("El usuario ya existe");
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/validar-password")
    public ResponseEntity<DtoRespuestaValidacionPasswd> validarPassword(@RequestBody Map<String, String> body) {
        String email = value(body, "name", "email");
        String password = value(body, "password", "pwd");
        return ResponseEntity.ok(userService.validatePassword(password, email));
    }

    @PostMapping("/cancelar")
    public ResponseEntity<?> cancelar(@RequestBody Map<String, String> credentials) {
        String email = value(credentials, "name", "email");
        String password = value(credentials, "password", "pwd");

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body("Credenciales vacías");
        }

        boolean result = this.userService.cancelarCuenta(email, password);
        if (!result) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Credenciales incorrectas o usuario no existe");
        }
        return ResponseEntity.ok("Cuenta cancelada exitosamente");
    }

    @PostMapping("/recuperar")
    public ResponseEntity<?> recuperar(@RequestBody Map<String, String> body) {
        String email = value(body, "email", "name");

        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest().body("Email vacío");
        }

        userService.solicitarRecuperacion(email);
        return ResponseEntity.ok("Si el email existe, se ha enviado un correo de recuperación");
    }

    @PostMapping("/resetPassword")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        String token = value(body, "token");
        String newPassword = value(body, "password", "pwd");

        if (token == null || token.isBlank() || newPassword == null || newPassword.isBlank()) {
            return ResponseEntity.badRequest().body("Token o nueva contraseña vacíos");
        }

        var recoveryEmail = userService.getRecoveryEmailIfTokenIsValid(token);
        if (recoveryEmail.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token inválido o expirado");
        }

        DtoRespuestaValidacionPasswd validation = userService.validatePassword(newPassword, recoveryEmail.get());
        if (!validation.strong()) {
            return ResponseEntity.badRequest().body(validation);
        }

        boolean ok = userService.resetPassword(token, newPassword);
        if (!ok) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token inválido o expirado");
        }
        return ResponseEntity.ok("Contraseña restablecida exitosamente");
    }

    // --- MÉTODOS HELPER ---

    private String value(Map<String, String> body, String primary) {
        return body.get(primary);
    }

    private String value(Map<String, String> body, String primary, String fallback) {
        String value = body.get(primary);
        if (value == null || value.isBlank()) {
            value = body.get(fallback);
        }
        return value;
    }
}