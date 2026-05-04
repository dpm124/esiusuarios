package edu.esi.ds.esiusuarios.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import edu.esi.ds.esiusuarios.auxiliares.Manager;
import edu.esi.ds.esiusuarios.dao.TokenDao;
import edu.esi.ds.esiusuarios.dao.UserDao;
import edu.esi.ds.esiusuarios.dto.DtoRespuestaValidacionPasswd;
import edu.esi.ds.esiusuarios.model.TokenSession;
import edu.esi.ds.esiusuarios.model.User;

@Service
public class UserService {

    @Autowired
    private ContraseñaPoliticasService passwordPolicyService;

    @Autowired
    private TokenRecuperacionService recoveryTokenService;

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

    public String registrar(String email, String password) {
        Optional<User> existente = userDao.findByEmail(email);
        if (existente.isPresent()) {
            return null;
        }

        if (!passwordPolicyService.isPasswordStrong(password, email)) {
            return "La contraseña no cumple con los requisitos de seguridad.";
        }

        User newUser = new User(email, encoder.encode(password));
        userDao.save(newUser);

        Manager.getInstance().getEmailService().sendEmail(email,
            "asunto", "Bienvenido a esiusuarios",
            "texto", "Bienvenido al sistema.");

        return "Le hemos enviado un email de confirmación a " + email;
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

    public boolean cancelarCuenta(String email, String password) {
        Optional<User> userOpt = userDao.findByEmail(email);
        if (userOpt.isEmpty()) {
            return false;
        }
        if (!encoder.matches(password, userOpt.get().getPassword())) {
            return false;
        }

        List<TokenSession> tokens = tokenDao.findByUsuario(userOpt.get());
        tokenDao.deleteAll(tokens);
        userDao.delete(userOpt.get());
        return true;
    }

    public boolean existeUsuario(String email) {
        return userDao.findByEmail(email).isPresent();
    }

    public String solicitarRecuperacion(String email) {
        return recoveryTokenService.solicitarRecuperacion(email);
    }

    public boolean resetPassword(String tokenValor, String nuevaPassword) {
        return recoveryTokenService.resetPassword(tokenValor, nuevaPassword);
    }

    public Optional<String> getRecoveryEmailIfTokenIsValid(String tokenValor) {
        return recoveryTokenService.getRecoveryEmailIfTokenIsValid(tokenValor);
    }

    public DtoRespuestaValidacionPasswd validatePassword(String password, String email) {
        return passwordPolicyService.validatePassword(password, email);
    }
}