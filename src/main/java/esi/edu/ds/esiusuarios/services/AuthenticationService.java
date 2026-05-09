package esi.edu.ds.esiusuarios.services;

import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import esi.edu.ds.esiusuarios.model.TokenSesion;
import esi.edu.ds.esiusuarios.model.User;
import esi.edu.ds.esiusuarios.dao.TokenDao;
import esi.edu.ds.esiusuarios.dao.UserDao;

@Service
public class AuthenticationService {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AuthenticationService.class);

    @Autowired
    private UserDao userDao;

    @Autowired
    private TokenDao tokenDao;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public String login(String email, String password) {
        Optional<User> user = userDao.findByEmail(email);
        if (user.isEmpty()) {
            log.warn("Intento de login con email no registrado: {}", email);
            return null;
        }
        if (!encoder.matches(password, user.get().getPassword())) {
            log.warn("Intento de login con contraseña incorrecta para el email: {}", email);
            return null;
        }

        TokenSesion token = new TokenSesion(user.get());
        tokenDao.save(token);
        return token.getValor();
    }

    public String checkToken(String token, String sessionId) {
        Optional<TokenSesion> tokenOpt = tokenDao.findByValor(token);
        if (tokenOpt.isEmpty()) {
            log.warn("Intento de verificación de token con valor no válido: {}", token);
            return null;
        }

        TokenSesion t = tokenOpt.get();
        long tiempoTranscurrido = System.currentTimeMillis() - t.getHora();
        if (tiempoTranscurrido > 120 * 60 * 1000) {
            tokenDao.delete(t);
            log.warn("Intento de verificación de token expirado: {}", token);
            return null;
        }
        return t.getUsuario().getEmail();
    }
}
