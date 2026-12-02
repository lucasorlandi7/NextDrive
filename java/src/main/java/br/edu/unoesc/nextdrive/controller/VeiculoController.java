package br.edu.unoesc.nextdrive.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.nextdrive.dao.CategoriaDAO;
import br.edu.unoesc.nextdrive.dao.VeiculoDAO;
import br.edu.unoesc.nextdrive.model.Categoria;
import br.edu.unoesc.nextdrive.model.StatusVeiculo;
import br.edu.unoesc.nextdrive.model.Veiculo;

/**
 * Recebe os pedidos do site sobre veículos e categorias.
 */
@RestController
public class VeiculoController {

    @Autowired
    private VeiculoDAO veiculoDAO;

    @Autowired
    private CategoriaDAO categoriaDAO;

    /**
     * Lista as categorias.
     *
     * @return a lista de categorias
     * @throws Exception se der erro no banco
     */
    @GetMapping(value = "/categorias")
    @ResponseBody
    public ResponseEntity<List<Categoria>> categorias() throws Exception {
        List<Categoria> categorias = categoriaDAO.listar();
        return new ResponseEntity<List<Categoria>>(categorias, HttpStatus.OK);
    }

    /**
     * Lista todos os veículos.
     *
     * @return a lista de veículos
     * @throws Exception se der erro no banco
     */
    @GetMapping(value = "/veiculos")
    @ResponseBody
    public ResponseEntity<List<Veiculo>> listar() throws Exception {
        List<Veiculo> veiculos = veiculoDAO.listar();
        return new ResponseEntity<List<Veiculo>>(veiculos, HttpStatus.OK);
    }

    /**
     * Cadastra um veículo novo.
     *
     * @param veiculo os dados do veículo (a categoria vem só com o id)
     * @return a mensagem de sucesso ou de erro
     */
    @PostMapping(value = "/veiculos")
    @ResponseBody
    public ResponseEntity<String> salvar(@RequestBody Veiculo veiculo) {
        if (veiculo.getPlaca() == null || veiculo.getPlaca().trim().isEmpty() || veiculo.getPlaca().length() > 8
                || veiculo.getModelo() == null || veiculo.getModelo().trim().isEmpty()) {
            return new ResponseEntity<String>("Informe a placa (até 8 caracteres) e o modelo.", HttpStatus.BAD_REQUEST);
        }
        if (veiculo.getAno() < 1990 || veiculo.getAno() > 2100) {
            return new ResponseEntity<String>("O ano precisa estar entre 1990 e 2100.", HttpStatus.BAD_REQUEST);
        }
        if (veiculo.getQuilometragem() < 0) {
            return new ResponseEntity<String>("A quilometragem não pode ser negativa.", HttpStatus.BAD_REQUEST);
        }
        if (veiculo.getCategoria() == null || veiculo.getCategoria().getId() == 0) {
            return new ResponseEntity<String>("Escolha a categoria.", HttpStatus.BAD_REQUEST);
        }
        veiculo.setPlaca(veiculo.getPlaca().toUpperCase());
        if (!veiculoDAO.salvar(veiculo)) {
            return new ResponseEntity<String>("Não foi possível salvar. Confira se a placa já está cadastrada.",
                    HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<String>("Veículo cadastrado.", HttpStatus.CREATED);
    }

    /**
     * Muda a situação do veículo para MANUTENCAO ou DISPONIVEL.
     *
     * @param id       o código do veículo
     * @param situacao MANUTENCAO ou DISPONIVEL
     * @return a mensagem de sucesso ou de erro
     */
    @PutMapping(value = "/veiculos/{id}/situacao")
    @ResponseBody
    public ResponseEntity<String> mudarSituacao(@PathVariable("id") int id,
            @RequestParam("situacao") String situacao) {
        if (!situacao.equals("MANUTENCAO") && !situacao.equals("DISPONIVEL")) {
            return new ResponseEntity<String>("Situação inválida.", HttpStatus.BAD_REQUEST);
        }
        if (!veiculoDAO.mudarSituacao(id, StatusVeiculo.valueOf(situacao))) {
            return new ResponseEntity<String>("Não foi possível mudar. Um veículo locado muda sozinho na devolução.",
                    HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<String>("Situação do veículo atualizada: " + situacao, HttpStatus.OK);
    }

    /**
     * Exclui um veículo.
     *
     * @param id o código do veículo
     * @return a mensagem de sucesso ou de erro
     */
    @DeleteMapping(value = "/veiculos/{id}")
    @ResponseBody
    public ResponseEntity<String> excluir(@PathVariable("id") int id) {
        if (!veiculoDAO.excluir(id)) {
            return new ResponseEntity<String>("Veículo não excluído (não existe ou já foi alugado).",
                    HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<String>("Veículo excluído.", HttpStatus.OK);
    }
}
