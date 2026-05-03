package esi.edu.ds.esiusuarios.http;

import org.springframework.beans.factory.annotation.Autowired;
import esi.edu.ds.esiusuarios.services.UserService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import esi.edu.ds.esiusuarios.dto.DtoRespuestaValidacionPasswd;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "http://localhost:4200") // se permite el acceso desde el frontend en localhost:4200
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
        // 1. Mapear claves EXACTAS del frontend (name y password)
        String email = body.get("name"); 
        String password = body.get("password");

        // 2. Validación de nulos/vacíos temprana
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body("Credenciales incompletas. Por favor, proporcione email y contraseña.");
        }

        // 3. Validación de fuerza de contraseña (nbvcxz)
        DtoRespuestaValidacionPasswd validation = this.userService.validatePassword(password, email);
        if (!validation.strong()) {
            return ResponseEntity.badRequest().body(validation); // Enviamos el feedback completo al frontend
        }

        // 4. Intento de registro ÚNICO
        String result = this.userService.registrar(email, password);

        if (result == null) {
            // 409 Conflict si el email ya existe
            return ResponseEntity.status(HttpStatus.CONFLICT).body("El usuario ya existe");
        }

        // 200 OK con el mensaje de éxito
        return ResponseEntity.ok(result);
    }

    @PostMapping("/validar-password")
    public ResponseEntity<DtoRespuestaValidacionPasswd> validarPassword(@RequestBody Map<String, String> body) {
        String email = body.get("name");
        if (email == null || email.isBlank()) {
            email = body.get("email");
        }

        String password = body.get("password");
        if (password == null || password.isBlank()) {
            password = body.get("password");
        }

        DtoRespuestaValidacionPasswd validation = userService.validatePassword(password, email);
        return ResponseEntity.ok(validation);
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

        // Devolvemos el mismo mensaje (no revelamos si el email existe o no)
        userService.solicitarRecuperacion(email);
        return ResponseEntity.ok("Si el email existe, se ha enviado un correo de recuperación");
    }

    @PostMapping("/resetPassword")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {

        String token = body.get("token");
        String newPassword = body.get("password");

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
}
