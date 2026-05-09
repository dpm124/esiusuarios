package edu.esi.ds.esiusuarios.model;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "token_sesion")
public class TokenSession {

    @Id
    @Column(length = 36)
    private String valor;

    private Long hora; // Hora de creación del token

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private User usuario;

    // Constructor vacío requerido por JPA
    public TokenSession() {
    }

    public TokenSession(User usuario) {
        this.valor = UUID.randomUUID().toString();
        this.hora = System.currentTimeMillis();
        this.usuario = usuario;
    }

    public String getValor() {
        return valor;
    }

    public Long getHora() {
        return hora;
    }

    public User getUsuario() {
        return usuario;
    }
}
