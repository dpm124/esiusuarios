package esi.edu.ds.esiusuarios.services;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.HashMap;

@Service
public class EmailServiceGmail extends EmailService {

    @Value("${email.username}")
    private String username;

    @Value("${email.appPassword}")
    private String appPassword;

    @Override
    public void sendEmail(String destinatario, Object... params) {
        // Convertimos los varargs en un mapa
        Map<String, String> mapParams = new HashMap<>();
        for (int i = 0; i < params.length; i += 2) {
            if (i + 1 < params.length) {
                mapParams.put((String) params[i], (String) params[i + 1]);
            }
        }

        String asunto = mapParams.getOrDefault("asunto", "Aviso de ESIusuarios");
        String contenido = mapParams.getOrDefault("texto", "");

        // Configuración SMTP Gmail
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(props, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, appPassword);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
            message.setSubject(asunto);
            message.setText(contenido);
            Transport.send(message);
            System.out.println("[SMTP-GMAIL] Correo enviado correctamente a: " + destinatario);
        } catch (MessagingException e) {
            System.err.println("[SMTP-ERROR] Error crítico al enviar: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
