    package com.gestaohospitalar.sistemahospitalar.notificacoes.entities.dto;

    import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.Notificacao;
    import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.enums.Prioridade;
    import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.enums.TipoNotificacao;

    import java.io.Serializable;
    import java.time.LocalDateTime;

    public class NotificacaoDTO implements Serializable {
        private static final long serialVersionUID = 1L;

        private Long id;
        private TipoNotificacao tipo ;
        private Prioridade prioridade ;
        private String titulo ;
        private String mensagem ;
        private String link ;
        private boolean lida ;
        private LocalDateTime criadaEm ;

        public NotificacaoDTO() {
        }

        public NotificacaoDTO(Notificacao obj){
            this.id = obj.getId();
            this.tipo = obj.getTipo();
            this.prioridade = obj.getPrioridade();
            this.titulo = obj.getTitulo();
            this.mensagem = obj.getMensagem();
            this.link = obj.getLink();
            this.lida = obj.isLida();
            this.criadaEm = obj.getCriadaEm();
        }

        public Long getId() {
            return id;
        }

        public Prioridade getPrioridade() {
            return prioridade;
        }

        public String getTitulo() {
            return titulo;
        }

        public String getMensagem() {
            return mensagem;
        }

        public String getLink() {
            return link;
        }

        public boolean isLida() {
            return lida;
        }

        public LocalDateTime getCriadaEm() {
            return criadaEm;
        }

        public TipoNotificacao getTipo() {
            return tipo;
        }
    }
