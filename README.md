# Calculadora distribuída com Java RMI

Projeto acadêmico de Sistemas Distribuídos. Um cliente de terminal descobre os métodos de um repositório remoto, envia os parâmetros e recebe o resultado. Cada processo servidor tem nome, Registry e porta de objeto próprios. É possível alternar de servidor sem fechar o cliente.

## Tecnologias

- Java 11 ou superior, apenas a biblioteca padrão (`java.rmi`, `java.io`, `java.net`).
- `javac` e `java` do JDK; sem Maven, Gradle, `rmic` ou dependências externas.
- PowerShell no Windows ou Bash no Linux para os scripts de compilação e teste.

## Estrutura

```text
src/main/java/br/edu/calculadorarmi/
  comum/      RepositorioRemoto, MetodoInfo, OperacaoInvalidaException
  servidor/   OperacoesMatematicas, RepositorioImpl, ServidorCalculadora
  cliente/    ClienteCalculadora
src/test/java/br/edu/calculadorarmi/TesteCalculadora.java
scripts/      compilar e testar para PowerShell e Bash
docs/         relatorio.md
build/        classes geradas (ignorado pelo Git)
```

Os PDFs originais `descricao_projeto.pdf` e `pratica02.pdf` permanecem como material de referência. O protótipo Java da raiz foi substituído pelo código em `src/` porque continha cálculos locais e não oferecia descoberta de métodos.

## Arquitetura e operações

`RepositorioRemoto` é a interface RMI compartilhada. Ela declara **12 métodos matemáticos remotos explícitos**, além das consultas ao repositório e do método genérico `executar(codigo, parametros)`. Todos declaram `RemoteException`; as operações também declaram `OperacaoInvalidaException`. O servidor registra uma implementação no Registry. `MetodoInfo` é serializável e informa código, nome, descrição e parâmetros.

O cliente de terminal pede o catálogo ao servidor; não possui uma tabela fixa de operações. Ao escolher um código, chama `executar` com os parâmetros informados. Outros clientes Java podem chamar diretamente `soma(a, b)`, `divisao(a, b)` etc. Os dois caminhos usam as mesmas validações e contas no processo servidor.

| Código | Método remoto | Parâmetros | Exemplo |
| --- | --- | --- | --- |
| 1 | `soma` | a, b | 5 + 3 = 8 |
| 2 | `subtracao` | a, b | 5 − 3 = 2 |
| 3 | `multiplicacao` | a, b | 5 × 3 = 15 |
| 4 | `divisao` | dividendo, divisor | 5 / 2 = 2,5 |
| 5 | `potenciacao` | base, expoente | 2³ = 8 |
| 6 | `raizQuadrada` | valor | √16 = 4 |
| 7 | `porcentagem` | valor, taxa (%) | 25% de 200 = 50 |
| 8 | `modulo` | dividendo, divisor | 10 % 3 = 1 |
| 9 | `valorAbsoluto` | valor | |-7| = 7 |
| 10 | `fatorial` | inteiro de 0 a 170 | 5! = 120 |
| 11 | `maximo` | a, b | max(4, 9) = 9 |
| 12 | `minimo` | a, b | min(4, 9) = 4 |

O servidor rejeita código desconhecido, quantidade incorreta de parâmetros, números não finitos, divisão ou módulo por zero, raiz de negativo, fatorial fora do domínio e resultado não finito. A exceção de operação inválida é transmitida ao cliente via RMI. O limite 170 para o fatorial evita `Infinity` em `double`.

## Compilar e testar

Instale um JDK 11 ou superior e confira `java -version` e `javac -version` no terminal. Na raiz do projeto:

Se o JDK estiver instalado mas não estiver no `PATH`, adicione sua pasta `bin` antes dos comandos. Nesta máquina, um JDK 17 foi extraído em `build/jdk-17.0.21.1+2` apenas para as verificações locais (essa pasta é ignorada pelo Git):

```powershell
$env:Path = (Resolve-Path 'build/jdk-17.0.21.1+2/bin').Path + ';' + $env:Path
```

Repita essa linha em cada terminal PowerShell que for usar. Em outras máquinas, ajuste o caminho para o JDK instalado.

**PowerShell (Windows):**

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\compilar.ps1
powershell -ExecutionPolicy Bypass -File .\scripts\testar.ps1
```

**Bash (Linux):**

```bash
bash scripts/compilar.sh
bash scripts/testar.sh
```

Os testes conferem as 12 operações, metadados e entradas inválidas. Também iniciam dois servidores Java em processos separados e obtêm seus stubs pelo RMI Registry. Invocam **cada um dos 12 métodos explícitos via RMI**, verificam exceções remotas, dirigem o menu do cliente para trocar de servidor e confirmam que o segundo continua disponível após o primeiro parar. As portas de teste são escolhidas automaticamente. Em 21/12/2026, a suíte passou com **87 verificações** no Windows usando JDK 17.0.21.1; o teste de integração usou o endereço local `127.0.0.1`.

Exemplo de chamada direta por outro cliente Java, após obter o stub do Registry:

```java
RepositorioRemoto repo = (RepositorioRemoto) LocateRegistry.getRegistry("127.0.0.1", 1099)
        .lookup("Servidor A");
double resultado = repo.divisao(10, 2); // chamada RMI ao método explícito
```

## Iniciar dois servidores e um cliente

Abra **três terminais** na raiz do projeto depois de compilar. Exemplo no mesmo computador (PowerShell):

```powershell
# Terminal 1: Registry 1099 e objeto remoto 1100
java -cp build/classes br.edu.calculadorarmi.servidor.ServidorCalculadora "Servidor A" 127.0.0.1 1099
```

```powershell
# Terminal 2: Registry 2099 e objeto remoto 2100
java -cp build/classes br.edu.calculadorarmi.servidor.ServidorCalculadora "Servidor B" 127.0.0.1 2099
```

```powershell
# Terminal 3: o cliente pode receber o primeiro endereço na linha de comando
java -cp build/classes br.edu.calculadorarmi.cliente.ClienteCalculadora 127.0.0.1 1099
```

No Linux, os comandos `java` acima são os mesmos. É possível iniciar o cliente sem argumentos para informar o endereço no menu. Os argumentos do servidor são `<nome> <ip-anunciado> <porta-registry> [porta-objeto]`. A porta do objeto usa `porta-registry + 1` quando omitida; pode ser informada explicitamente, desde que seja diferente. Cada servidor ocupa as duas portas indicadas. Encerre cada processo com `Ctrl+C`.

### Exemplo de interação

```text
Conectado ao repositório 'Servidor A' em 127.0.0.1:1099.
Opção: 2
Métodos disponíveis: 12
Opção: 3
1 - Soma (2 parâmetro(s)): Soma dois valores.
...
Opção: 4
Código do método: 1
Primeiro valor: 2
Segundo valor: 3
Resultado: 5.0
Opção: 5
Escolha o próximo servidor.
Opção: 1
IP ou hostname: 127.0.0.1
Porta do Registry: 2099
Conectado ao repositório 'Servidor B' em 127.0.0.1:2099.
```

O menu aceita vírgula ou ponto decimal. Uma conexão indisponível mostra erro e permite tentar outro servidor sem reiniciar.

## Computadores diferentes na mesma rede

1. Descubra o IPv4 de cada computador servidor (`ipconfig` no Windows ou `ip addr` no Linux). Use esse IP no argumento `ip-anunciado`, por exemplo `192.168.1.20`; **não use `127.0.0.1` para acesso de outro computador**.
2. No firewall de cada servidor, permita conexões TCP de entrada nas portas do Registry **e** do objeto remoto. Exemplo: 1099/1100 no primeiro e 2099/2100 no segundo. Use portas diferentes se os servidores estiverem na mesma máquina.
3. Compile o projeto com o mesmo contrato compartilhado no cliente e nos servidores. Inicie os servidores com seus IPs reais e conecte o cliente ao IP e à porta do Registry de cada um.

O servidor define `java.rmi.server.hostname` **antes** de exportar o objeto e rejeita endereços curinga como `0.0.0.0` e `::`. Assim, o stub entregue pelo Registry contém o IP anunciado. O Registry serve para a descoberta inicial; a execução usa a porta do objeto remoto. Ambos os endereços precisam ser alcançáveis. A comunicação entre computadores diferentes requer uma verificação na rede de apresentação; os testes automáticos cobrem apenas comunicação local. Para a demonstração, execute os processos em uma rede confiável.

## Roteiro sugerido para 7 minutos

1. **1 min:** objetivo, processos separados e diagrama da arquitetura em `docs/relatorio.md`.
2. **1 min:** interface `Remote`, `RemoteException`, Registry e metadados serializáveis.
3. **3 min:** iniciar dois servidores, listar métodos, executar contas e trocar de servidor.
4. **1 min:** mostrar erros de divisão por zero e servidor indisponível.
5. **1 min:** executar testes e concluir com a diferença entre chamada local e remota.
