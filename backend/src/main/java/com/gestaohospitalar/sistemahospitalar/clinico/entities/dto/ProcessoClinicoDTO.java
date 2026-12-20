package com.gestaohospitalar.sistemahospitalar.clinico.entities.dto;

import com.gestaohospitalar.sistemahospitalar.clinico.entities.*;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.Prescricao;
import com.gestaohospitalar.sistemahospitalar.prescricao.entities.dto.PrescricaoDTO;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

public class ProcessoClinicoDTO {

    private Long id;
    private String numeroProcesso;
    private LocalDate dataAbertura;
    private String paciente;
    private Set<NotaClinicaDTO> notaClinica = new HashSet<>();
    private Set<AlergiaDTO> alergia = new HashSet<>();
    private Set<DiagnosticoDTO> diagnostico = new HashSet<>();
    private Set<PrescricaoDTO> prescricao = new HashSet<>();

    public ProcessoClinicoDTO() {
    }

    public ProcessoClinicoDTO(ProcessoClinico obj) {
        this.id = obj.getId();
        this.numeroProcesso = obj.getNumeroProcesso();
        this.dataAbertura = obj.getDataAbertura();
        this.paciente = obj.getPaciente().getNome();
        for(NotaClinica nc : obj.getNotaClinica()) {
            NotaClinicaDTO ncDTO = new NotaClinicaDTO(nc);
            notaClinica.add(ncDTO);
        }
        for(Alergia a : obj.getAlergia()) {
            AlergiaDTO aDTO = new AlergiaDTO(a);
            alergia.add(aDTO);
        }
        for(Diagnostico d : obj.getDiagnostico()) {
            DiagnosticoDTO dDTO = new DiagnosticoDTO(d);
            diagnostico.add(dDTO);
        }
        for(Prescricao p : obj.getPrescricao()) {
            PrescricaoDTO pDTO = new PrescricaoDTO(p);
            prescricao.add(pDTO);
        }

    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroProcesso() {
        return numeroProcesso;
    }

    public void setNumeroProcesso(String numeroProcesso) {
        this.numeroProcesso = numeroProcesso;
    }

    public LocalDate getDataAbertura() {
        return dataAbertura;
    }

    public void setDataAbertura(LocalDate dataAbertura) {
        this.dataAbertura = dataAbertura;
    }

    public String getPaciente() {
        return paciente;
    }

    public void setPaciente(String paciente) {
        this.paciente = paciente;
    }

    public Set<NotaClinicaDTO> getNotaClinica() {
        return notaClinica;
    }

    public Set<AlergiaDTO> getAlergia() {
        return alergia;
    }

    public Set<DiagnosticoDTO> getDiagnostico() {
        return diagnostico;
    }

    public Set<PrescricaoDTO> getPrescricao() {
        return prescricao;
    }
}
