package com.fatec.sistemamudancas.controller.pagina;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.fatec.sistemamudancas.entity.ClienteEntity;
import com.fatec.sistemamudancas.service.ClienteService;

/**
 * Controller apenas para as telas Thymeleaf de clientes.
 * A API REST continua disponível em /clienteapi.
 */
@Controller
@RequestMapping("/clientes")
public class ClientePaginaController {

    private final ClienteService clienteService;

    public ClientePaginaController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // Tela inicial: http://localhost:8080/clientes
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("clientes", clienteService.procurar());
        return "clientes";
    }

    // Exibe o formulário de um novo cliente.
    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("cliente", new ClienteEntity());
        model.addAttribute("edicao", false);
        return "cliente-form";
    }

    // Formulário HTML envia POST; a API REST continua usando os métodos originais.
    @PostMapping("/salvar")
    public String salvar(@ModelAttribute("cliente") ClienteEntity cliente,
            Model model, RedirectAttributes redirect) {

        String erro = validarCamposBasicos(cliente);

        if (erro != null) {
            model.addAttribute("erro", erro);
            model.addAttribute("edicao", false);
            return "cliente-form";
        }

        try {
            clienteService.salvar(cliente);
            redirect.addFlashAttribute("mensagem", "Cliente cadastrado com sucesso.");
            return "redirect:/clientes";
        } catch (RuntimeException ex) {
            model.addAttribute("erro",
                    "Não foi possível cadastrar. Verifique os dados, principalmente se o CPF já está cadastrado.");
            model.addAttribute("edicao", false);
            return "cliente-form";
        }
    }

    // Carrega o cadastro existente para preencher o formulário.
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        try {
            ClienteEntity cliente = clienteService.buscarPorId(id);

            if (cliente == null) {
                redirect.addFlashAttribute("erro", "Cliente não encontrado.");
                return "redirect:/clientes";
            }

            model.addAttribute("cliente", cliente);
            model.addAttribute("edicao", true);
            return "cliente-form";
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("erro", "Cliente não encontrado.");
            return "redirect:/clientes";
        }
    }

    // O formulário utiliza POST para atualizar, sem alterar o PUT da API REST.
    @PostMapping("/atualizar/{id}")
    public String atualizar(@PathVariable Integer id,
            @ModelAttribute("cliente") ClienteEntity cliente,
            Model model, RedirectAttributes redirect) {

        String erro = validarCamposBasicos(cliente);

        if (erro != null) {
            cliente.setIdCliente(id);
            model.addAttribute("erro", erro);
            model.addAttribute("edicao", true);
            return "cliente-form";
        }

        try {
            ClienteEntity atualizado = clienteService.atualizar(id, cliente);

            if (atualizado == null) {
                redirect.addFlashAttribute("erro", "Cliente não encontrado.");
            } else {
                redirect.addFlashAttribute("mensagem", "Cliente atualizado com sucesso.");
            }

            return "redirect:/clientes";
        } catch (RuntimeException ex) {
            cliente.setIdCliente(id);
            model.addAttribute("erro",
                    "Não foi possível atualizar. Verifique se o cliente existe e se os dados são válidos.");
            model.addAttribute("edicao", true);
            return "cliente-form";
        }
    }

    // Exclusão via formulário HTML. DELETE /clienteapi/{id} permanece igual.
    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Integer id, RedirectAttributes redirect) {
        try {
            if (clienteService.excluir(id)) {
                redirect.addFlashAttribute("mensagem", "Cliente excluído com sucesso.");
            } else {
                redirect.addFlashAttribute("erro", "Cliente não encontrado.");
            }
        } catch (RuntimeException ex) {
            redirect.addFlashAttribute("erro", "Não foi possível excluir o cliente informado.");
        }

        return "redirect:/clientes";
    }

    // Validação simples para formulários: não altera a Entity nem a API REST.
    private String validarCamposBasicos(ClienteEntity cliente) {
        if (cliente.getNomeCliente() == null || cliente.getNomeCliente().isBlank()) {
            return "Informe o nome do cliente.";
        }

        if (cliente.getCpf() == null || cliente.getCpf().isBlank()) {
            return "Informe o CPF do cliente.";
        }

        return null;
    }

}
