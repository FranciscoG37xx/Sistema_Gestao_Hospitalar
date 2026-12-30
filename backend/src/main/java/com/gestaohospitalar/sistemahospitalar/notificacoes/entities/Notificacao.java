package com.gestaohospitalar.sistemahospitalar.notificacoes.entities;

import com.gestaohospitalar.sistemahospitalar.identidade.entities.Utilizador;
import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.enums.Prioridade;
import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.enums.TipoNotificacao;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class Notificacao implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne
    @JoinColumn(name = "utilizador_id", nullable = false)
    private Utilizador utilizador;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private TipoNotificacao tipo ;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Prioridade prioridade ;
    @Column(nullable = false, length = 150)
    private String titulo ;
    @Column(nullable = false, length = 500)
    private String mensagem ;
    @Column(length = 255)
    private String link ;
    @Column(nullable = false)
    private boolean lida ;
    @Column(name = "criada_em", nullable = false)
    private LocalDateTime criadaEm ;

    public Notificacao() {
    }

    public Notificacao(Long id, Utilizador utilizador, TipoNotificacao tipo, Prioridade prioridade, String titulo, String mensagem, String link, boolean lida, LocalDateTime criadaEm) {
        this.id = id;
        this.utilizador = utilizador;
        this.tipo = tipo;
        this.prioridade = prioridade;
        this.titulo = titulo;
        this.mensagem = mensagem;
        this.link = link;
        this.lida = lida;
        this.criadaEm = criadaEm;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Utilizador getUtilizador() {
        return utilizador;
    }

    public void setUtilizador(Utilizador utilizador) {
        this.utilizador = utilizador;
    }

    public TipoNotificacao getTipo() {
        return tipo;
    }

    public void setTipo(TipoNotificacao tipo) {
        this.tipo = tipo;
    }

    public Prioridade getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(Prioridade prioridade) {
        this.prioridade = prioridade;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public boolean isLida() {
        return lida;
    }

    public void setLida(boolean lida) {
        this.lida = lida;
    }

    public LocalDateTime getCriadaEm() {
        return criadaEm;
    }

    public void setCriadaEm(LocalDateTime criadaEm) {
        this.criadaEm = criadaEm;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Notificacao that = (Notificacao) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
    public void marcarComoLida(){
        this.lida = true ;
    }
}


