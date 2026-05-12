package br.com.framework;

import br.com.framework.annotations.Controller;
import br.com.framework.annotations.DeleteMapping;
import br.com.framework.annotations.GetMapping;
import br.com.framework.annotations.PostMapping;
import br.com.framework.core.HttpRequest;
import br.com.framework.core.HttpResponse;

import java.util.ArrayList;
import java.util.List;

@Controller
public class ContatoController {

    private final List<String[]> contatos = new ArrayList<>();

    public ContatoController() {
        contatos.add(new String[]{"João da Silva", "21999990000", "joao@gmail.com"});
        contatos.add(new String[]{"Maria Souza", "21988880000", "maria@gmail.com"});
    }

    @GetMapping("/contatos")
    public HttpResponse listar() {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < contatos.size(); i++) {
            String[] c = contatos.get(i);
            json.append("{")
                    .append("\"nome\":\"").append(c[0]).append("\",")
                    .append("\"celular\":\"").append(c[1]).append("\",")
                    .append("\"email\":\"").append(c[2]).append("\"")
                    .append("}");
            if (i < contatos.size() - 1) json.append(",");
        }
        json.append("]");
        return HttpResponse.ok(json.toString());
    }

    @PostMapping("/contatos")
    public HttpResponse adicionar(HttpRequest req) {
        String body = req.getBody();
        if (body == null || body.isBlank()) {
            return HttpResponse.badRequest("{\"erro\":\"body vazio\"}");
        }

        String[] partes = body.split(",");
        if (partes.length != 3) {
            return HttpResponse.badRequest("{\"erro\":\"formato: nome,celular,email\"}");
        }

        contatos.add(new String[]{partes[0].trim(), partes[1].trim(), partes[2].trim()});
        return HttpResponse.created("{\"mensagem\":\"contato adicionado\"}");
    }

    @DeleteMapping("/contatos/{nome}")
    public HttpResponse excluir(HttpRequest req) {
        String nome = req.getPathParam("nome");
        boolean removido = contatos.removeIf(c -> c[0].equalsIgnoreCase(nome));

        if (!removido) {
            return HttpResponse.notFound("{\"erro\":\"contato não encontrado\"}");
        }
        return HttpResponse.ok("{\"mensagem\":\"contato removido\"}");
    }

    @GetMapping("/contatos/{nome}")
    public HttpResponse buscar(HttpRequest req) {
        String nome = req.getPathParam("nome");
        return contatos.stream()
                .filter(c -> c[0].equalsIgnoreCase(nome))
                .findFirst()
                .map(c -> HttpResponse.ok(
                        "{\"nome\":\"" + c[0] + "\"," +
                                "\"celular\":\"" + c[1] + "\"," +
                                "\"email\":\"" + c[2] + "\"}"
                ))
                .orElse(HttpResponse.notFound("{\"erro\":\"não encontrado\"}"));
    }


}
