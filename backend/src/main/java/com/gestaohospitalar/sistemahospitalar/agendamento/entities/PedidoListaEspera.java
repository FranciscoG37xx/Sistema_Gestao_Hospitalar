package com.gestaohospitalar.sistemahospitalar.agendamento.entities;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoPedidoEspera;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Especialidade;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Medico;
import com.gestaohospitalar.sistemahospitalar.identidade.entities.Paciente;
import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class PedidoListaEspera implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "data_pedido", nullable = false)
    private LocalDateTime dataPedido;
    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;
    @Column(name = "data_fim", nullable = false)
    private LocalDate dataFim;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private EstadoPedidoEspera estado;

    @ManyToOne
    @JoinColumn(name = "paciente_id", nullable = false)
    private Paciente paciente ;

    @ManyToOne
    @JoinColumn(name="medico_id")
    private Medico medico;

    @ManyToOne
    @JoinColumn(name = "especialidade_id")
    private Especialidade especialidade;

    @OneToOne
    @JoinColumn(name = "consulta_id")
    private Consulta consulta;

    public PedidoListaEspera(Long id , LocalDate dataInicio, LocalDateTime dataPedido, LocalDate dataFim, EstadoPedidoEspera estadoPedidoEspera , Paciente paciente, Medico medico, Especialidade especialidade , Consulta consulta) {
        this.id = id;
        this.dataInicio = dataInicio;
        this.dataPedido = dataPedido;
        this.dataFim = dataFim;
        this.estado = estadoPedidoEspera;
        this.paciente = paciente;
        this.medico = medico;
        this.especialidade = especialidade;
        this.consulta= consulta;
    }

    public PedidoListaEspera() {
    }

    public LocalDateTime getDataPedido() {
        return dataPedido;
    }

    public void setDataPedido(LocalDateTime dataPedido) {
        this.dataPedido = dataPedido;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public EstadoPedidoEspera getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedidoEspera estado) {
        this.estado = estado;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Medico getMedico() {
        return medico;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }

    public Especialidade getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(Especialidade especialidade) {
        this.especialidade = especialidade;
    }

    public Consulta getConsulta() {
        return consulta;
    }

    public void setConsulta(Consulta consulta) {
        this.consulta = consulta;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        PedidoListaEspera that = (PedidoListaEspera) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    public boolean eCompativel(Vaga v){
        if (estado != EstadoPedidoEspera.ATIVO ){
            return false;
        }
        if(medico != null && !Objects.equals(medico.getId(),v.getMedico().getId())){
            return false ;
        }
        if(especialidade != null &&  !v.getMedico().getEspecialidade().contains(especialidade)){
            return false ;
        }
        LocalDate diaVaga = v.getInicio().toLocalDate() ;
        if(diaVaga.isBefore(dataInicio) || diaVaga.isAfter(dataFim) ){
            return false ;

        }

        return true ;
    }
    public void atender(Consulta c){
        if(estado != EstadoPedidoEspera.ATIVO){
            throw new IllegalStateException("Only active request can be attended");
        }
        this.estado = EstadoPedidoEspera.ATENDIDO;
        this.consulta = c ;
    }
}
