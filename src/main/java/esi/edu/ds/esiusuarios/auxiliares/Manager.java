package esi.edu.ds.esiusuarios.auxiliares;

import esi.edu.ds.esiusuarios.services.EmailService;
import esi.edu.ds.esiusuarios.services.EmailServiceFalso;

public class Manager {

    private static Manager yo;
    private EmailService emailService;

    private Manager() {
        this.emailService = new EmailServiceFalso();
    }

    public synchronized static Manager getInstance() {
        if (yo == null) {
            yo = new Manager();
        }
        return yo;
    }

    public EmailService getEmailService() {
        return this.emailService;
    }

}
