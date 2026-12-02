package br.edu.unoesc.nextdrive.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import br.edu.unoesc.nextdrive.dao.ClienteDAO;
import br.edu.unoesc.nextdrive.model.Cliente;

/**
 * Recebe os pedidos do site sobre clientes: listar, cadastrar e excluir.
 */
@RestController
public class ClienteController {

    @Autowired
    private ClienteDAO clienteDAO;

    /**
     * Lista todos os clientes.
     *
     * @return a lista de clientes
     * @throws Exception se der erro no banco
     */
    @GetMapping(value = "/clientes")
    @ResponseBody
    public ResponseEntity<List<Cliente>> listar() throws Exception {
        List<Cliente> clientes = clienteDAO.listar();
        return new ResponseEntity<List<Cliente>>(clientes, HttpStatus.OK);
    }

    /**
     * Cadastra um cliente novo.
     *
     * @param cliente os dados do cliente
     * @return a mensagem de sucesso ou de erro
     */
    @PostMapping(value = "/clientes")
    @ResponseBody
    public ResponseEntity<String> salvar(@RequestBody Cliente cliente) {
        if (cliente.getNome() == null || cliente.getNome().trim().isEmpty() || cliente.getEmail() == null
                || cliente.getEmail().trim().isEmpty()) {
            return new ResponseEntity<String>("Preencha o nome e o e-mail.", HttpStatus.BAD_REQUEST);
        }
        if (cliente.getCpf() == null || !cliente.getCpf().matches("\\d{11}")) {
            return new ResponseEntity<String>("O CPF precisa ter 11 números.", HttpStatus.BAD_REQUEST);
        }
        if (cliente.getCnhNumero() == null || !cliente.getCnhNumero().matches("\\d{11}")) {
            return new ResponseEntity<String>("A CNH precisa ter 11 números.", HttpStatus.BAD_REQUEST);
        }
        if (cliente.getCnhValidade() == null) {
            return new ResponseEntity<String>("Informe a validade da CNH.", HttpStatus.BAD_REQUEST);
        }
        if (!clienteDAO.salvar(cliente)) {
            return new ResponseEntity<String>("Não foi possível salvar. Confira se o CPF ou o e-mail já estão cadastrados.",
                    HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<String>("Cliente cadastrado.", HttpStatus.CREATED);
    }

    /**
     * Exclui um cliente.
     *
     * @param id o código do cliente
     * @return a mensagem de sucesso ou de erro
     */
    @DeleteMapping(value = "/clientes/{id}")
    @ResponseBody
    public ResponseEntity<String> excluir(@PathVariable("id") int id) {
        if (!clienteDAO.excluir(id)) {
            return new ResponseEntity<String>("Cliente não excluído (não existe ou já alugou um veículo).",
                    HttpStatus.BAD_REQUEST);
        }
        return new ResponseEntity<String>("Cliente excluído.", HttpStatus.OK);
    }
}
