package com.gestaohospitalar.sistemahospitalar.agendamento.repository;

import com.gestaohospitalar.sistemahospitalar.agendamento.entities.PedidoListaEspera;
import com.gestaohospitalar.sistemahospitalar.agendamento.entities.enums.EstadoPedidoEspera;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoListaEsperaRepository extends JpaRepository<PedidoListaEspera , Long > {
    List<PedidoListaEspera> findByEstadoOrderByDataPedidoAsc(EstadoPedidoEspera estado );
}
