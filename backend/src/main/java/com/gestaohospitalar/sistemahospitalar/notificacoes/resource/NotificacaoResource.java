package com.gestaohospitalar.sistemahospitalar.notificacoes.resource;

import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.Notificacao;
import com.gestaohospitalar.sistemahospitalar.notificacoes.entities.dto.NotificacaoDTO;
import com.gestaohospitalar.sistemahospitalar.notificacoes.service.NotificacaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/notifications")
public class NotificacaoResource {

    @Autowired
    private NotificacaoService service;

    @GetMapping(value = "/user/{utilizadorId}")
    public ResponseEntity<List<NotificacaoDTO>> listar(@PathVariable Long utilizadorId) {
        List<Notificacao> lista = service.listar(utilizadorId);
        List<NotificacaoDTO> listaDto = lista.stream().map(x -> new NotificacaoDTO(x)).collect(Collectors.toList());
        return ResponseEntity.ok().body(listaDto);
    }
    @GetMapping(value = "/user/{utilizadorId}/unread-count")
    public ResponseEntity <Long> unreadCount (@PathVariable Long utilizadorId){
        Long naoLidas = service.contarNaoLidas(utilizadorId) ;
        return ResponseEntity.ok(naoLidas);
    }
    @PutMapping (value = "/{id}/read")
    public ResponseEntity <NotificacaoDTO> read (@PathVariable Long id){
        Notificacao notificacao = service.marcarComoLida(id);
        return ResponseEntity.ok(new NotificacaoDTO(notificacao)) ;
    }
}