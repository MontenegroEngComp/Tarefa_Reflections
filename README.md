# Leitura da Anotação Tabela com Reflection

Atividade do curso Desenvolvedor Back-End Java (EBAC), Módulo 19: um programa que lê, em tempo de execução, o nome da tabela informado na anotação `@Tabela` de cada classe e o imprime no console. Com esse nome, também monta o texto de uma consulta SQL.

**Autora:** Clarisse Montenegro

## Objetivo

Usar **reflection** para obter uma informação que está na classe, e não em um objeto. O programa recebe uma classe qualquer, procura a anotação `@Tabela` e mostra o valor dela.

A anotação foi criada na atividade anterior, no repositório [Tarefa_Annotation](https://github.com/MontenegroEngComp/Tarefa_Annotation). Lá ela só guardava o nome da tabela; aqui esse nome passa a ser lido.

| Classe | Anotação | O programa imprime |
|---|---|---|
| [Cliente](src/reflections/Cliente.java) | `@Tabela("tb_cliente")` | `Cliente -> tb_cliente` |
| [Produto](src/reflections/Produto.java) | `@Tabela(value = "tb_produto")` | `Produto -> tb_produto` |
| [Endereco](src/reflections/Endereco.java) | Nenhuma | Uma mensagem de erro clara |

## Como funciona

```mermaid
flowchart LR
    Main -->|Cliente.class| LeitorDeTabela
    LeitorDeTabela -->|lê com reflection| Tabela["@Tabela"]
    LeitorDeTabela -->|tb_cliente| Main
```

A leitura acontece no método `lerNome`, em [LeitorDeTabela](src/reflections/LeitorDeTabela.java), em três passos:

| Passo | Código | O que faz |
|---|---|---|
| 1. Verificar | `classe.isAnnotationPresent(Tabela.class)` | Confere se a classe tem a anotação. Se não tiver, lança `IllegalArgumentException` |
| 2. Obter | `classe.getAnnotation(Tabela.class)` | Devolve a anotação da classe |
| 3. Ler | `tabela.value()` | Devolve o nome da tabela |

Sem o passo 1, `getAnnotation` devolveria `null` para `Endereco`, e o passo 3 causaria um `NullPointerException`, que não explica o problema.

Depois do passo 3, o método ainda recusa um nome vazio. O compilador obriga a informar um texto em `@Tabela`, mas aceita `@Tabela("")`.

O parâmetro do método é `Class<?>`, que aceita qualquer classe. Por isso o leitor não precisa conhecer `Cliente` nem `Produto`, e uma nova classe anotada funciona sem mudar o código dele.

### Por que a anotação precisa de `RUNTIME`

A política de retenção define até quando a anotação existe:

| `@Retention` | Onde a anotação fica | Pode ser lida por reflection |
|---|---|---|
| `SOURCE` | Só no código-fonte | Não |
| `CLASS` (padrão) | No código-fonte e no arquivo `.class` | Não |
| `RUNTIME` | No código-fonte, no `.class` e na memória, com o programa em execução | Sim |

Com `CLASS` no lugar de `RUNTIME`, o programa compila do mesmo jeito, mas informa que nenhuma das três classes tem a anotação.

### Da anotação à consulta

[MontadorDeConsulta](src/reflections/MontadorDeConsulta.java) mostra um uso prático do valor lido. O nome da tabela vem da anotação, e as colunas vêm dos atributos da classe, obtidos com `getDeclaredFields()`:

```text
SELECT nome, cpf FROM tb_cliente
```

Atributos `static` ficam de fora, porque pertencem à classe e não a cada registro. Bibliotecas de banco de dados, como as que seguem a JPA, usam essa mesma ideia.

## Melhorias aplicadas

O enunciado pede para ler a anotação e imprimir o nome da tabela. Além disso, o projeto tem:

| Melhoria | Antes | Agora |
|---|---|---|
| Nome de tabela vazio | `@Tabela("")` imprimia `Cliente -> `, sem nenhum aviso | Mensagem que informa a classe e o problema |
| Consulta a partir da anotação | O nome lido era só impresso | O nome é usado para montar um `SELECT` com os atributos da classe |
| Classe sem atributos | Não se aplicava | Mensagem clara, em vez de um `SELECT` sem colunas |

## Ambiente

| Item | Versão |
|---|---|
| Java (JDK) | 11 ou superior |
| JDK usado nos testes | 21.0.13, com o código compilado também em modo de compatibilidade com o Java 11 (`--release 11`) |

O projeto usa só a biblioteca padrão do Java. Não há dependências para instalar.

## Instalação

```powershell
git clone https://github.com/MontenegroEngComp/Tarefa_Reflections.git
cd Tarefa_Reflections
```

## Execução

Na raiz do projeto, compile e execute:

```powershell
javac -encoding UTF-8 -d out -sourcepath src src/reflections/Main.java
java -cp out reflections.Main
```

O primeiro comando gera os arquivos compilados na pasta `out/`, que fica fora do Git. O segundo inicia o programa.

## Saída

```text
Cliente -> tb_cliente
Produto -> tb_produto
Erro: A classe Endereco não tem a anotação @Tabela

SELECT nome, cpf FROM tb_cliente
SELECT codigo, nome FROM tb_produto
```

A linha de erro faz parte da demonstração: `Endereco` não tem a anotação de propósito.

## Cenários verificados

| Cenário | Resultado |
|---|---|
| Classes com a anotação, na forma curta e na completa | O nome da tabela é impresso |
| Classe sem a anotação | Mensagem de erro, sem encerrar o programa |
| Anotação com nome vazio ou só com espaços | Mensagem de erro com o nome da classe |
| Consulta de uma classe com atributo `static` | O atributo `static` não entra nas colunas |
| Consulta de uma classe sem atributos | Mensagem de erro com o nome da classe |
| Trocar o nome só na anotação de `Cliente` | A saída muda, sem alterar `Main` nem `LeitorDeTabela` |
| Trocar `RUNTIME` por `CLASS` | A leitura das três classes e as consultas caem na mensagem de erro |

## Organização do código

| Classe | Responsabilidade |
|---|---|
| [Tabela](src/reflections/Tabela.java) | Anotação que guarda o nome da tabela |
| [Cliente](src/reflections/Cliente.java), [Produto](src/reflections/Produto.java) e [Endereco](src/reflections/Endereco.java) | Classes usadas na demonstração |
| [LeitorDeTabela](src/reflections/LeitorDeTabela.java) | Lê a anotação com reflection |
| [MontadorDeConsulta](src/reflections/MontadorDeConsulta.java) | Monta o texto do `SELECT` com a tabela e os atributos |
| [Main](src/reflections/Main.java) | Chama o leitor e o montador e imprime os resultados |

## Limites do projeto

- A consulta é só um texto impresso. Não há banco de dados, e nenhum comando é executado.
- As colunas têm o mesmo nome dos atributos. O Java não garante a ordem em que `getDeclaredFields()` os devolve, então a ordem das colunas pode variar.
- As classes lidas são definidas no código, em `Main`.
