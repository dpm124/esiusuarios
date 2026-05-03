package esi.edu.ds.esiusuarios.services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import esi.edu.ds.esiusuarios.dto.DtoRespuestaValidacionPasswd;
import me.gosimple.nbvcxz.Nbvcxz;
import me.gosimple.nbvcxz.resources.Configuration;
import me.gosimple.nbvcxz.resources.ConfigurationBuilder;
import me.gosimple.nbvcxz.resources.Dictionary;
import me.gosimple.nbvcxz.resources.Feedback;
import me.gosimple.nbvcxz.scoring.Result;

@Service
public class ContraseñaPoliticasService {

    public DtoRespuestaValidacionPasswd validatePassword(String password, String email) {
        if (password == null || password.isBlank()) {
            return new DtoRespuestaValidacionPasswd(false, 0, "La contraseña está vacía.", List.of("Introduce una contraseña."));
        }

        Result result = new Nbvcxz(buildConfigurationWithEmail(email)).estimate(password);
        Feedback feedback = result.getFeedback();

        return new DtoRespuestaValidacionPasswd(
            result.getBasicScore() >= 3,
            result.getBasicScore(),
            feedback.getWarning(),
            feedback.getSuggestion()
        );
    }

    public boolean isPasswordStrong(String password, String email) {
        if (password == null || password.isBlank()) return false;

        Result result = new Nbvcxz(buildConfigurationWithEmail(email)).estimate(password);
        return result.getBasicScore() >= 3;
    }

    private Configuration buildConfigurationWithEmail(String email) {
        List<Dictionary> dictionaries = new ArrayList<>(ConfigurationBuilder.getDefaultDictionaries());

        if (email != null && !email.isBlank()) {
            HashMap<String, Integer> emailDictionary = new HashMap<>();
            String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
            emailDictionary.put(normalizedEmail, 1);

            int atIndex = normalizedEmail.indexOf('@');
            if (atIndex > 0) {
                String localPart = normalizedEmail.substring(0, atIndex);
                String domainPart = normalizedEmail.substring(atIndex + 1);

                if (!localPart.isBlank()) {
                    emailDictionary.put(localPart, 1);
                }
                if (!domainPart.isBlank()) {
                    emailDictionary.put(domainPart, 1);
                }
            }

            dictionaries.add(new Dictionary("email", emailDictionary, true));
        }

        return new ConfigurationBuilder()
            .setDictionaries(dictionaries)
            .createConfiguration();
    }
}