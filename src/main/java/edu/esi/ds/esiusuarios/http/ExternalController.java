package edu.esi.ds.esiusuarios.http;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import edu.esi.ds.esiusuarios.services.UserService;

@RestController
public class ExternalController {

    @Autowired
    private UserService userService;

    @GetMapping("/checkToken/{token}")
    public String checkToken(@PathVariable String token) { 

        if (token == null || token.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Token no puede ser vacío");
        }
        String userName = this.userService.checkToken(token, null);
        if (userName == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token no válido");
        }
        return userName;
    }
}