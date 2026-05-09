package edu.esi.ds.esiusuarios.http;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import edu.esi.ds.esiusuarios.services.AuthenticationService;


@RestController
@RequestMapping("/external")
@CrossOrigin(origins = "http://localhost:4200")
public class ExternalController {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExternalController.class);

    
    @Autowired
    private AuthenticationService authenticationService;

    @GetMapping("/checkToken/{token}")
    public String checkToken(@PathVariable String token, @RequestHeader("X-Internal-Secret") String secret) {
        
        // OWASP A01 - Control de acceso:
        // Este endpoint solo debe ser llamado por esientradas, no por el frontend.
        // Se verifica una cabecera secreta compartida entre ambos backends.
        if (!"secreto-esi-interno-2025".equals(secret)) {
            log.warn("Intento de acceso no autorizado a /external/checkToken");
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acceso no autorizado");
        }

        if(token == null || token.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token no puede ser vacío");
        }
        String userName = this.authenticationService.checkToken(token, null);
        if(userName == null) {
            log.warn("Intento de verificación de token inválido: {}", token);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido");
        }
        return userName;
    }
}

