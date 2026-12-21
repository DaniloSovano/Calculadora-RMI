# Relatório técnico — Calculadora distribuída Java RMI

## Objetivo

Implementar uma calculadora distribuída com cliente e múltiplos servidores independentes. O cliente consulta o repositório de métodos de um servidor, escolhe uma operação pelo código e solicita a execução remota. A solução usa apenas o JDK e uma interface de terminal.

## Arquitetura

```mermaid
flowchart LR
    C[ClienteCalculadora] -->|list / lookup| RA[Registry A]
    C -->|list / lookup| RB[Registry B]
    RA -->|stub| C
    RB -->|stub| C
    C -->|consultas / executar / 12 métodos explícitos| A[RepositorioImpl A]
    C -->|consultas / executar / 12 métodos explícitos| B[RepositorioImpl B]
    A --> OA[OperacoesMatematicas A]
    B --> OB[OperacoesMatematicas B]
```

Há três camadas de código. `comum` contém o contrato `RepositorioRemoto`, os metadados `MetodoInfo` e a exceção de domínio. `servidor` contém o catálogo, os cálculos, a implementação remota e a inicialização do processo. `cliente` contém o menu e a comunicação. Cada processo servidor cria um Registry próprio e exporta um objeto remoto próprio. O cliente seleciona o processo pelo IP e pela porta do Registry.

## Funcionamento do RMI

1. O servidor define `java.rmi.server.hostname` para o IP que os clientes conseguem alcançar.
2. `UnicastRemoteObject.exportObject` exporta a implementação na porta do objeto e produz um stub.
3. `LocateRegistry.createRegistry` cria o Registry na porta configurada; `rebind` associa o nome do repositório ao stub.
4. O cliente chama `list` e `lookup` no Registry. O objeto obtido implementa `RepositorioRemoto`.
5. O cliente chama `getNome`, `getQuantidadeMetodos` e `listarMetodos`. Os objetos `MetodoInfo` são serializados e enviados por valor.
6. O cliente de terminal chama `executar` com código e parâmetros. Um cliente Java também pode chamar um dos 12 métodos explícitos, como `soma` ou `fatorial`, no stub. Os dois caminhos chegam à mesma validação e cálculo em `OperacoesMatematicas`; o resultado `double`, ou uma `OperacaoInvalidaException`, volta ao cliente.

`RepositorioRemoto` declara os 12 métodos matemáticos remotos: `soma`, `subtracao`, `multiplicacao`, `divisao`, `potenciacao`, `raizQuadrada`, `porcentagem`, `modulo`, `valorAbsoluto`, `fatorial`, `maximo` e `minimo`. Cada assinatura declara `RemoteException` e `OperacaoInvalidaException`. O método `executar` continua disponível para a descoberta dinâmica e execução por código. O Java gera os stubs dinamicamente; `rmic` não é necessário. O Registry não executa a conta: ele fornece o stub. Por isso tanto a porta do Registry quanto a porta do objeto devem estar abertas para o cliente.

## Decisões de implementação

- **Catálogo remoto:** cada operação possui código, nome, descrição e nomes dos parâmetros. O cliente usa esse catálogo para apresentar as opções e pedir os valores, sem cadastrar as operações localmente.
- **Métodos explícitos sem lógica duplicada:** cada método da interface delega ao mesmo despachante usado por `executar`, preservando validações e sem criar uma segunda implementação matemática.
- **Um Registry por processo:** nomes e portas distintos tornam os servidores independentes e facilitam a demonstração. Ambos oferecem as 12 operações, mas cada um mantém seu próprio repositório.
- **`double` para entradas e saída:** simplifica a interface e permite operações como raiz e potência. São rejeitados `NaN`, infinito e resultados não finitos. O fatorial aceita apenas inteiros de 0 a 170.
- **Erros de domínio separados dos erros de rede:** `OperacaoInvalidaException` comunica entradas matematicamente inválidas; `RemoteException` comunica falhas de transporte. O cliente mostra mensagens diferentes e permite reconectar após falha de comunicação.
- **Sem dependências externas:** compilação e testes usam somente `javac`, `java` e a biblioteca padrão. Isso facilita a reprodução em Windows e Linux.

## Exemplo de execução

```text
Servidor A: java -cp build/classes br.edu.calculadorarmi.servidor.ServidorCalculadora "Servidor A" 127.0.0.1 1099
Servidor B: java -cp build/classes br.edu.calculadorarmi.servidor.ServidorCalculadora "Servidor B" 127.0.0.1 2099
Cliente:    java -cp build/classes br.edu.calculadorarmi.cliente.ClienteCalculadora 127.0.0.1 1099
```

O cliente consulta 12 métodos no Servidor A e executa `1` (soma) com `2` e `3`, recebendo `5.0`. Depois escolhe “Conectar a outro servidor”, informa `127.0.0.1:2099`, consulta o nome “Servidor B” e executa `11` (máximo) com `4` e `9`, recebendo `9.0`. Em ambos os casos a conta é feita no processo servidor.

Para acesso de outra máquina, o argumento de IP do servidor deve ser o endereço da interface de rede acessível ao cliente, e as duas portas de cada servidor precisam aceitar conexões TCP. O README contém os passos detalhados.

## Testes e avaliação

`TesteCalculadora` verifica todas as operações, metadados, divisão e módulo por zero, fatorial e raiz fora do domínio, parâmetros ausentes, `NaN` e resultados infinitos. Na integração, inicia dois processos servidores, obtém stubs dos seus Registries e invoca os **12 métodos explícitos via RMI**, além do método genérico. Verifica exceções de domínio transmitidas pelo RMI, executa uma sessão do cliente com troca de servidor, encerra o primeiro e confirma que o segundo continua atendendo. Execute com `scripts/testar.ps1` ou `scripts/testar.sh`.

Execução realizada em 21/12/2026: compilação e **87 verificações passaram** no Windows com JDK 17.0.21.1 e comunicação local (`127.0.0.1`). A comunicação entre computadores distintos não foi executada nesse teste; depende dos IPs e das regras de firewall da rede usada na apresentação.

## Limitações conhecidas

O projeto é demonstrativo: não implementa autenticação, criptografia nem descoberta automática entre máquinas. O usuário informa IP e porta do Registry. O tipo `double` pode ter arredondamentos comuns a ponto flutuante; não é adequado a cálculos financeiros exatos.
