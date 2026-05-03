package esi.edu.ds.esiusuarios.http;

import org.springframework.beans.factory.annotation.Autowired;
import esi.edu.ds.esiusuarios.services.UserService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.Map;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import esi.edu.ds.esiusuarios.dto.DtoRespuestaValidacionPasswd;

@RestController
@RequestMapping("/users")
@CrossOrigin(origins = "http://localhost:4200") // se permite el acceso desde el frontend en localhost:4200
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public String login(@RequestBody Map<String, String> credentials) {

        JSONObject jsonCredentials = new JSONObject(credentials);
        String name = jsonCredentials.getString("name");
        String password = jsonCredentials.getString("pwd");

        if (name.isEmpty() || password.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Crendenciales vacías");
        }
        
        //Comporbar si el usuario existe
        if (!userService.existeUsuario(name)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no existe");
        }

        String resutl = this.userService.login(name, password);
        if (resutl == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Crendenciales incorrectas");
        }
        return resutl;
    }

    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody Map<String, String> credentials) {

        JSONObject jsonCredentials = new JSONObject(credentials);
        String email = jsonCredentials.getString("name");
        String password = jsonCredentials.getString("pwd");

        if (email.isEmpty() || password.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Crendenciales vacías");
        }

        DtoRespuestaValidacionPasswd validation = this.userService.validatePassword(password, email);
        if (!validation.strong()) {
            return ResponseEntity.badRequest().body(validation);
        }

        String result = this.userService.registrar(email, password);

        if (result == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya existe");
        }
        return ResponseEntity.ok(result);
    }

    @PostMapping("/cancelar")
    public String cancelar(@RequestBody Map<String, String> credentials) {

        JSONObject jsonCredentials = new JSONObject(credentials);
        String email = jsonCredentials.getString("name");
        String password = jsonCredentials.getString("pwd");

        if (email.isEmpty() || password.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Crendenciales vacías");
        }

        boolean result = this.userService.cancelarCuenta(email, password);
        if (!result) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas o usuario no existe");
        }
        return "Cuenta cancelada exitosamente";
    }

    @PostMapping("/recuperar")
    public String recuperar(@RequestBody Map<String, String> body) {

        JSONObject jsonRequest = new JSONObject(body);
        String email = jsonRequest.getString("email");

        if (email.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email vacío");
        }

        // Devolvmeos el msimo mensaje (no revelamos si el email existe o no)
        userService.solicitarRecuperacion(email);
        return "Si el email existe, se ha enviado un correo de recuperación";
    }

    @PostMapping("/resetPassword")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> body) {

        JSONObject jsonRequest = new JSONObject(body);
        String token = jsonRequest.getString("token");
        String newPassword = jsonRequest.getString("pwd");

        if (token.isEmpty() || newPassword.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token o nueva contraseña vacíos");
        }

        var recoveryEmail = userService.getRecoveryEmailIfTokenIsValid(token);
        if (recoveryEmail.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido o expirado");
        }

        DtoRespuestaValidacionPasswd validation = userService.validatePassword(newPassword, recoveryEmail.get());
        if (!validation.strong()) {
            return ResponseEntity.badRequest().body(validation);
        }

        boolean ok = userService.resetPassword(token, newPassword);
        if (!ok) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido o expirado");
        }
        return ResponseEntity.ok("Contraseña restablecida exitosamente");
    }
}
