# Java HTTP Server — Mini Framework MVC do Zero

Servidor HTTP e mini framework MVC construído com **Java puro**, sem dependências externas. O objetivo é entender como frameworks como o Spring Boot funcionam internamente — desde o protocolo TCP/HTTP até roteamento via Reflection e Annotations.

---

## Sobre o projeto

Este projeto implementa do zero:

- Um servidor TCP com `ServerSocket`
- Leitura e escrita do protocolo HTTP manualmente
- Roteamento de requisições via `Reflection API`
- Annotations customizadas (`@Controller`, `@GetMapping`, `@PostMapping`, `@DeleteMapping`)
- Suporte a parâmetros dinâmicos de URL (`/contatos/{nome}`)
- Pool de threads para atender múltiplos clientes simultaneamente

---

## Estrutura do projeto

```
src/
  framework/
    annotations/
      Controller.java       # marca uma classe como controller
      GetMapping.java       # mapeia rotas GET
      PostMapping.java      # mapeia rotas POST
      DeleteMapping.java    # mapeia rotas DELETE
    core/
      Servidor.java         # ServerSocket + pool de threads
      Roteador.java         # escaneia classes e mapeia rotas via Reflection
      HttpRequest.java      # parseia a requisição HTTP
      HttpResponse.java     # monta a resposta HTTP
  app/
    ContatoController.java  # controller de exemplo usando as annotations
    Main.java               # ponto de entrada — registra controllers e inicia o servidor
```

---

## Como executar

**Pré-requisitos:** Java 17 ou superior.

```bash
# clone o repositório
git clone https://github.com/Kelder-dasilva/server_socket_http.git
cd server_socket_http

# compile
javac -d out -sourcepath src src/app/Main.java

# execute
java -cp out app.Main
```

O servidor sobe em `http://localhost:8080`.

---

## Endpoints disponíveis

| Método   | Rota                  | Descrição               |
|----------|-----------------------|-------------------------|
| `GET`    | `/contatos`           | Lista todos os contatos |
| `GET`    | `/contatos/{nome}`    | Busca contato por nome  |
| `POST`   | `/contatos`           | Adiciona novo contato   |
| `DELETE` | `/contatos/{nome}`    | Remove contato por nome |

### Exemplos com curl

```bash
# listar todos
curl http://localhost:8080/contatos

# buscar por nome
curl http://localhost:8080/contatos/João%20da%20Silva

# adicionar (formato: nome,celular,email)
curl -X POST http://localhost:8080/contatos \
     -d "Felipe Junior,21977770000,felipe@gmail.com"

# excluir
curl -X DELETE http://localhost:8080/contatos/Maria%20Souza
```
---

## Aprendizados

Este projeto foi desenvolvido como exercício de aprendizado de Java, sem o uso de frameworks externos. Cada camada foi construída do zero para entender o que acontece por baixo de ferramentas como Spring Boot — desde o protocolo TCP até o roteamento dinâmico via Reflection.
