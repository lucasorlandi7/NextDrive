package br.edu.unoesc.nextdrive.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Locação: o carro está com o cliente. Guarda as datas, a quilometragem e o valor final.
 */
public class Locacao {

    private static final BigDecimal MULTA_ATRASO = new BigDecimal("0.30");

    private int id;
    private Reserva reserva;
    private Veiculo veiculo;
    private LocalDate dataRetirada;
    private LocalDate dataDevolucaoReal;
    private int kmSaida;
    private Integer kmChegada;
    private BigDecimal valorFinal;
    private StatusLocacao status = StatusLocacao.ABERTA;

    public Locacao(Reserva reserva, Veiculo veiculo, LocalDate dataRetirada) {
        this.reserva = reserva;
        this.veiculo = veiculo;
        this.dataRetirada = dataRetirada;
        this.kmSaida = veiculo.getQuilometragem();
    }

    /**
     * Calcula o valor final: as diárias mais a multa dos dias de atraso.
     * A multa é de 30% da diária por dia de atraso. Menos de um dia conta como um dia.
     *
     * @param devolucaoReal a data em que o carro foi devolvido
     * @return o valor final, com duas casas decimais
     */
    public BigDecimal calcularValorFinal(LocalDate devolucaoReal) {
        BigDecimal diaria = reserva.getCategoria().getValorDiaria();
        long dias = ChronoUnit.DAYS.between(dataRetirada, devolucaoReal);
        if (dias < 1) {
            dias = 1;
        }
        long atraso = ChronoUnit.DAYS.between(reserva.getDataDevolucaoPrevista(), devolucaoReal);
        if (atraso < 0) {
            atraso = 0;
        }
        BigDecimal valor = diaria.multiply(BigDecimal.valueOf(dias));
        BigDecimal multa = diaria.multiply(MULTA_ATRASO).multiply(BigDecimal.valueOf(atraso));
        return valor.add(multa).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Encerra a locação: guarda a quilometragem, a data da devolução e o valor final.
     *
     * @param kmChegada     a quilometragem do carro na devolução
     * @param devolucaoReal a data em que o carro foi devolvido
     */
    public void encerrar(int kmChegada, LocalDate devolucaoReal) {
        this.kmChegada = kmChegada;
        this.dataDevolucaoReal = devolucaoReal;
        this.valorFinal = calcularValorFinal(devolucaoReal);
        this.status = StatusLocacao.ENCERRADA;
    }

    /**
     * Calcula quanto ainda falta pagar.
     *
     * @param totalPago o que o cliente já pagou
     * @return o valor que falta pagar
     */
    public BigDecimal saldoDevedor(BigDecimal totalPago) {
        if (valorFinal == null) {
            return BigDecimal.ZERO;
        }
        return valorFinal.subtract(totalPago);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Reserva getReserva() {
        return reserva;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public LocalDate getDataDevolucaoReal() {
        return dataDevolucaoReal;
    }

    public void setDataDevolucaoReal(LocalDate dataDevolucaoReal) {
        this.dataDevolucaoReal = dataDevolucaoReal;
    }

    public int getKmSaida() {
        return kmSaida;
    }

    public void setKmSaida(int kmSaida) {
        this.kmSaida = kmSaida;
    }

    public Integer getKmChegada() {
        return kmChegada;
    }

    public void setKmChegada(Integer kmChegada) {
        this.kmChegada = kmChegada;
    }

    public BigDecimal getValorFinal() {
        return valorFinal;
    }

    public void setValorFinal(BigDecimal valorFinal) {
        this.valorFinal = valorFinal;
    }

    public StatusLocacao getStatus() {
        return status;
    }

    public void setStatus(StatusLocacao status) {
        this.status = status;
    }
}
