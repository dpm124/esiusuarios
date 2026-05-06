package edu.esi.ds.esiusuarios.services;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import edu.esi.ds.esiusuarios.model.TokenSession;
import edu.esi.ds.esiusuarios.model.User;
import edu.esi.ds.esiusuarios.dao.TokenDao;
import edu.esi.ds.esiusuarios.dao.UserDao;

@Service
public class AuthenticationService {

    @Autowired
    private UserDao userDao;
        
    @Autowired
    private TokenDao tokenDao;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public String login(String email, String password) {
        Optional<User> user = userDao.findByEmail(email);
        if (user.isEmpty()) {
            return null;
        }
        if (!encoder.matches(password, user.get().getPassword())) {
            return null;
        }

        TokenSession token = new TokenSession(user.get());
        tokenDao.save(token);
        return token.getValor();
    }


    public String checkToken(String token, String sessionId) {
        Optional<TokenSession> tokenOpt = tokenDao.findByValor(token);
        if (tokenOpt.isEmpty()) {
            return null;
        }

        TokenSession t = tokenOpt.get();
        long tiempoTranscurrido = System.currentTimeMillis() - t.getHora();
        if (tiempoTranscurrido > 10 * 60 * 1000) {
            tokenDao.delete(t);
            return null;
        }
        return t.getUsuario().getEmail();
    }
}
