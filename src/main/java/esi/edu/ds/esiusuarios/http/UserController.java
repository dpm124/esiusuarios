package esi.edu.ds.esiusuarios.http;

import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import esi.edu.ds.esiusuarios.dto.DtoRespuestaValidacionPasswd;
import esi.edu.ds.esiusuarios.services.AccountService;
import esi.edu.ds.esiusuarios.services.TokenRecuperacionService;
import esi.edu.ds.esiusuarios.services.ContraseñaPoliticasService;
import esi.edu.ds.esiusuarios.services.AuthenticationService;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    @Autowired
    private AccountService userService;

    @Autowired
    private TokenRecuperacionService tokenRecuperacionService;

    @Autowired
    private ContraseñaPoliticasService contraseñaPoliticasService;

    @Autowired
    private AuthenticationService authenticationService;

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

        String result = this.authenticationService.login(name, password);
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
            return ResponseEntity.badRequest()
                    .body("Credenciales incompletas. Por favor, proporcione email y contraseña.");
        }

        DtoRespuestaValidacionPasswd validation = this.contraseñaPoliticasService.validatePassword(password, email);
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
        return ResponseEntity.ok(contraseñaPoliticasService.validatePassword(password, email));
    }

    @PostMapping("/cancelar")
    public ResponseEntity<?> cancelar(@RequestBody Map<String, String> credentials) {
        String email = value(credentials, "name", "email");
        String password = value(credentials, "pwd", "password");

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

        // Devolvemos el mismo mensaje (no revelamos si el email existe o no)
        tokenRecuperacionService.solicitarRecuperacion(email);
        return ResponseEntity.ok("Si el email existe, se ha enviado un correo de recuperación");
    }

    @PostMapping("/resetPassword")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {
        String token = value(body, "token");
        String newPassword = value(body, "pwd", "password");

        if (token == null || token.isBlank() || newPassword == null || newPassword.isBlank()) {
            return ResponseEntity.badRequest().body("Token o nueva contraseña vacíos");
        }

        var recoveryEmail = tokenRecuperacionService.getRecoveryEmailIfTokenIsValid(token);
        if (recoveryEmail.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token inválido o expirado");
        }

        DtoRespuestaValidacionPasswd validation = contraseñaPoliticasService.validatePassword(newPassword,
                recoveryEmail.get());
        if (!validation.strong()) {
            return ResponseEntity.badRequest().body(validation);
        }

        boolean ok = tokenRecuperacionService.resetPassword(token, newPassword);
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
        String val = body.get(primary);
        if (val == null || val.isBlank()) {
            val = body.get(fallback);
        }
        return val;
    }
}
