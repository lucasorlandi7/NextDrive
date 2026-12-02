package br.edu.unoesc.nextdrive.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Reserva de um carro de uma categoria, feita por um cliente.
 */
public class Reserva {

    private int id;
    private Cliente cliente;
    private Categoria categoria;
    private LocalDate dataRetiradaPrevista;
    private LocalDate dataDevolucaoPrevista;
    private StatusReserva status = StatusReserva.ATIVA;

    public Reserva(Cliente cliente, Categoria categoria, LocalDate dataRetiradaPrevista,
            LocalDate dataDevolucaoPrevista) {
        this.cliente = cliente;
        this.categoria = categoria;
        this.dataRetiradaPrevista = dataRetiradaPrevista;
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
    }

    /**
     * Cancela a reserva. Só uma reserva ativa pode ser cancelada.
     *
     * @return true se a reserva foi cancelada
     */
    public boolean cancelar() {
        if (status != StatusReserva.ATIVA) {
            return false;
        }
        status = StatusReserva.CANCELADA;
        return true;
    }

    /**
     * Calcula quanto vai custar, pelos dias reservados. Menos de um dia conta como um dia.
     *
     * @return o valor estimado
     */
    public BigDecimal estimativa() {
        long dias = ChronoUnit.DAYS.between(dataRetiradaPrevista, dataDevolucaoPrevista);
        if (dias < 1) {
            dias = 1;
        }
        return categoria.getValorDiaria().multiply(BigDecimal.valueOf(dias));
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public LocalDate getDataRetiradaPrevista() {
        return dataRetiradaPrevista;
    }

    public LocalDate getDataDevolucaoPrevista() {
        return dataDevolucaoPrevista;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public void setStatus(StatusReserva status) {
        this.status = status;
    }
}
