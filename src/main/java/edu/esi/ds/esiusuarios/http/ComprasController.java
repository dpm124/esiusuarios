package edu.esi.ds.esiusuarios.http;

import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.beans.factory.annotation.Autowired;
import edu.esi.ds.esiusuarios.services.AuthenticationService;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@RestController
@RequestMapping("/compras")
public class ComprasController {

    @Autowired
    private AuthenticationService authenticationService;

    @PutMapping("/comprar")
    public String comprar(HttpSession session, HttpServletResponse response, @RequestBody String userToken)
            throws IOException {

        String sessionId = session.getId();
        if (userToken == null || userToken.isEmpty()) {
            response.sendRedirect("http://ww.uclm.es");
            return null;
        }

        return this.authenticationService.checkToken(userToken, sessionId);

    }

}
