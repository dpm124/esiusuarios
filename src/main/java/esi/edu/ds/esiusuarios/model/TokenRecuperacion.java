package esi.edu.ds.esiusuarios.model;

import jakarta.persistence.*;
import java.util.UUID;

@Entity 
@Table(name = "token_recuperacion")
public class TokenRecuperacion {

    @Id
    @Column(length = 36)
    private String valor;

    private long hora;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private User usuario;

    public TokenRecuperacion() {}

    public TokenRecuperacion(User usuario) {
        this.valor = UUID.randomUUID().toString();
        this.hora = System.currentTimeMillis();
        this.usuario = usuario;
    }

    public String getValor() {
        return valor;
    }

    public long getHora() {
        return hora;
    }

    public User getUsuario() {
        return usuario;
    }

}
