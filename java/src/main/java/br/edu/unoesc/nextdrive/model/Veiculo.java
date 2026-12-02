package br.edu.unoesc.nextdrive.model;

/**
 * Carro da locadora. Ele sempre pertence a uma categoria.
 */
public class Veiculo {

    private int id;
    private String placa;
    private String modelo;
    private int ano;
    private int quilometragem;
    private StatusVeiculo status = StatusVeiculo.DISPONIVEL;
    private Categoria categoria;

    public Veiculo() {
    }

    public Veiculo(String placa, String modelo, int ano, int quilometragem, Categoria categoria) {
        this.placa = placa;
        this.modelo = modelo;
        this.ano = ano;
        this.quilometragem = quilometragem;
        this.categoria = categoria;
    }

    /**
     * Diz se o carro pode ser alugado agora.
     *
     * @return true se o carro está disponível
     */
    public boolean estaDisponivel() {
        return status == StatusVeiculo.DISPONIVEL;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        this.ano = ano;
    }

    public int getQuilometragem() {
        return quilometragem;
    }

    public void setQuilometragem(int quilometragem) {
        this.quilometragem = quilometragem;
    }

    public StatusVeiculo getStatus() {
        return status;
    }

    public void setStatus(StatusVeiculo status) {
        this.status = status;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
}
