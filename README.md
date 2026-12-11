<p align="center">
  <img src="src/main/resources/public/logo.png" alt="Resenhex Feirex - Pitica Tech" width="520">
</p>


**Equipe:** Pitica Tech  🤖
# Resenhex Feirex !!! ヾ(⌐■_■)ノ♪

**Equipe:** Pitica Tech  🤖


## Integrantes ᕦ⁠(⁠ ⁠⊡⁠ ⁠益⁠ ⁠⊡⁠ ⁠)⁠ᕤ
* Guilherme Oliveira
* Luis Eduardo
* Marcelo Henrique
* Daniel de Almeida

## Problema e Solução (⁠╯⁠°⁠□⁠°⁠）⁠╯⁠︵⁠ ⁠┻⁠━⁠┻

Pequenos comerciantes da Feira da Prata e do centro de Santa Inês frequentemente enfrentam perdas de mercadorias (hortifrúti e grãos) e prejuízos financeiros por realizarem o controle de vendas e reposição de forma manual. 

O **Resenhex Feirex** é um sistema desenvolvido em **Java** e dados em **SQL (Padrão DAO)** para gerenciar o cadastro de produtos, registrar entradas e saídas diárias e alertar quando um item atingir o estoque mínimo.


## Atualizações importantes!
foi constatado um erro de estruturação do código ao longo do projeto, os commits foram de certa maneira, 
comprometidos até certo ponto, pedimos que considere mesmo assim, pedimos desculpa pela discrepância do mesmo, agradecemos pela atenção!


## Estrutura do Repo.☜(ಠ⁠_⁠ಠ ⁠)
* `/src/main/java/feira/` - Código-fonte em Java (POO + DAO + Servidor Web)
* `/src/main/resources/public/` - Interface Web (HTML, CSS e JavaScript)
* `pom.xml` - Gerenciamento de dependências e build com Maven


## ⚡ Como Executar o Código

### Pré-requisitos
* **JDK (Java Development Kit)** instalado
* **Apache Maven** instalado (baixa automaticamente o driver SQLite JDBC definido no `pom.xml`)

### 1. Interface Web (Recomendado)
Na raiz do projeto (onde está o arquivo `pom.xml`), execute:

```bash
mvn compile exec:java -Dexec.mainClass="feira.web.Servidor"

```

Abra `http://localhost:8080` no navegador. Usa o mesmo banco `feira.db` da versão de terminal.

caso não apareça: aperte crtl + c e digite no terminal `mvn compile && java -cp "target/classes:$(mvn dependency:build-classpath -Dmdep.outputFile=/dev/stdout -q)" feira.web.Servidor` , ele irá apresentar o endereço local do html diretamente

### 2. Versão de Terminal (Java CLI)

Caso queira executar o menu interativo diretamente pelo terminal, rode na raiz do projeto:

```bash
mvn compile exec:java -Dexec.mainClass="feira.Main"

```

## Conexão com SQLite

A classe `Conexao.java` (`feira.util.Conexao`) utiliza o driver JDBC gerenciado pelo Maven para estabelecer conexão com o banco de dados SQLite.

A URL de conexão utilizada é `jdbc:sqlite:feira.db`.

A tabela `produto` é criada automaticamente na primeira execução caso ainda não exista.

# Diagrama de Classes

```mermaid
classDiagram
    class Produto {
        -int id
        -String nome
        -double preco
        -int quantidade
        -int estoqueMinimo
        +vender(int qtd)
        +adicionarEstoque(int qtd)
        +isEstoqueBaixo() boolean
    }

    class ProdutoDAO {
        <<interface>>
        +inserir(Produto)
        +atualizar(Produto)
        +remover(int id)
        +buscarPorId(int id) Produto
        +listarTodos() List~Produto~
    }

    class ProdutoDAOImpl {
        +inserir(Produto)
        +atualizar(Produto)
        +remover(int id)
        +buscarPorId(int id) Produto
        +listarTodos() List~Produto~
    }

    class Conexao {
        +getConexao() Connection
        +criarTabela()
    }

    class Main {
        +main(String[] args)
    }

    class Servidor {
        +main(String[] args)
    }

    ProdutoDAO <|.. ProdutoDAOImpl
    ProdutoDAOImpl ..> Produto
    ProdutoDAOImpl ..> Conexao
    Main --> ProdutoDAO
    Main ..> Produto
    Main ..> Conexao
    Servidor --> ProdutoDAO
    Servidor ..> Produto
    Servidor ..> Conexao

```

```

---

### Observação rápida para quando você rodar no Codespaces
Como o projeto usa **SQLite** (`jdbc:sqlite:feira.db`), Basta rodar `mvn compile exec:java -Dexec.mainClass="feira.web.Servidor"` no terminal do Codespaces que o arquivo `feira.db` e a tabela `produto` são criados automaticamente.

```
