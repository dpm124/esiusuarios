package edu.esi.ds.esiusuarios.http;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import edu.esi.ds.esiusuarios.services.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/compras")
public class ComprasController {

    @Autowired
    private UserService usuariosService;

    @PutMapping("/comprar")
    public void comprar(HttpSession session, HttpServletResponse response, @RequestBody String userToken)
        throws IOException {

        String sessionId = session.getId();
        if (userToken == null | userToken.isEmpty()) {
            response.sendRedirect("http://www.uclm.es/"); // redirige a la página de inicio de sesión si el token no es válido
            return;
        }
    }

    

    
}
