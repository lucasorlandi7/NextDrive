package br.edu.unoesc.nextdrive.model;

import java.math.BigDecimal;

/**
 * Categoria do carro. Cada categoria tem o seu valor de diária.
 */
public class Categoria {

    private int id;
    private String nome;
    private BigDecimal valorDiaria;

    public Categoria() {
    }

    public Categoria(int id, String nome, BigDecimal valorDiaria) {
        this.id = id;
        this.nome = nome;
        this.valorDiaria = valorDiaria;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getValorDiaria() {
        return valorDiaria;
    }

    public void setValorDiaria(BigDecimal valorDiaria) {
        this.valorDiaria = valorDiaria;
    }
}
