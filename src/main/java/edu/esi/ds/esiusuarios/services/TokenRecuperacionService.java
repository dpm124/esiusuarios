package edu.esi.ds.esiusuarios.services;

import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import edu.esi.ds.esiusuarios.auxiliares.Manager;
import edu.esi.ds.esiusuarios.dao.TokenRecuperacionDao;
import edu.esi.ds.esiusuarios.dao.UserDao;
import edu.esi.ds.esiusuarios.model.TokenRecuperacion;
import edu.esi.ds.esiusuarios.model.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Service
public class TokenRecuperacionService {

    @Autowired
    private TokenRecuperacionDao tokenRecuperacionDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private ContraseñaPoliticasService passwordPolicyService;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public String solicitarRecuperacion(String email) {
        Optional<User> userOpt = userDao.findByEmail(email);
        if (userOpt.isEmpty()) {
            return null;
        }

        List<TokenRecuperacion> anteriores = tokenRecuperacionDao.findByUsuario(userOpt.get());
        tokenRecuperacionDao.deleteAll(anteriores);

        TokenRecuperacion token = new TokenRecuperacion(userOpt.get());
        tokenRecuperacionDao.save(token);

        String enlace = "http://localhost:4200/resetPassword?token=" + token.getValor();
        Manager.getInstance().getEmailService().sendEmail(email,
            "asunto", "Recuperación de contraseña",
            "texto", "Haz clic en este enlace para restablecer tu contraseña: " + enlace);

        return "Si el email existe, recibirás un correo con instrucciones.";
    }

    public boolean resetPassword(String tokenValor, String nuevaPassword) {
        Optional<TokenRecuperacion> tokenOpt = findValidRecoveryToken(tokenValor);
        if (tokenOpt.isEmpty()) {
            return false;
        }

        TokenRecuperacion token = tokenOpt.get();
        if (!passwordPolicyService.isPasswordStrong(nuevaPassword, token.getUsuario().getEmail())) {
            return false;
        }

        User user = token.getUsuario();
        user.setPassword(encoder.encode(nuevaPassword));
        userDao.save(user);
        tokenRecuperacionDao.delete(token);
        return true;
    }

    public Optional<String> getRecoveryEmailIfTokenIsValid(String tokenValor) {
        return findValidRecoveryToken(tokenValor).map(token -> token.getUsuario().getEmail());
    }

    private Optional<TokenRecuperacion> findValidRecoveryToken(String tokenValor) {
        Optional<TokenRecuperacion> tokenOpt = tokenRecuperacionDao.findByValor(tokenValor);
        if (tokenOpt.isEmpty()) {
            return Optional.empty();
        }

        TokenRecuperacion token = tokenOpt.get();
        long tiempoTranscurrido = System.currentTimeMillis() - token.getHora();
        if (tiempoTranscurrido > 15 * 60 * 1000) {
            tokenRecuperacionDao.delete(token);
            return Optional.empty();
        }

        return tokenOpt;
    }
}