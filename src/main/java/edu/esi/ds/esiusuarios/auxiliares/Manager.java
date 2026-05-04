package edu.esi.ds.esiusuarios.auxiliares;

import edu.esi.ds.esiusuarios.services.EmailService;
import edu.esi.ds.esiusuarios.services.EmailServiceFalso;
import edu.esi.ds.esiusuarios.services.EmailServiceGmail;

public class Manager {

    private static Manager yo;
    private EmailService emailService;

    private Manager() {
    }

    public synchronized static Manager getInstance() {
        if (yo == null) {
            yo = new Manager();
        }
        return yo;
    }

    // El puente: permite que Spring nos pase el servicio con los @Value ya cargados
    public void setEmailService(EmailService emailService) {
        this.emailService = emailService;
    }

    public EmailService getEmailService() {
        return this.emailService;
    }

}
