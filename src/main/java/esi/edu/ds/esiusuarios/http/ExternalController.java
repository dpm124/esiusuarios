package esi.edu.ds.esiusuarios.http;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import esi.edu.ds.esiusuarios.services.AuthenticationService;

@RestController
@RequestMapping("/external")
@CrossOrigin(origins = "http://localhost:4200")
public class ExternalController {

    @Autowired
    private AuthenticationService authenticationService;

    @GetMapping("/checkToken/{token}")
    public String checkToken(@PathVariable String token) {

        if (token == null || token.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token no puede ser vacío");
        }
        String userName = this.authenticationService.checkToken(token, null);
        if (userName == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido");
        }
        return userName;
    }
}
