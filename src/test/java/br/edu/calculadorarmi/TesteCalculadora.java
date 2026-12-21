package br.edu.calculadorarmi;

import br.edu.calculadorarmi.comum.MetodoInfo;
import br.edu.calculadorarmi.comum.OperacaoInvalidaException;
import br.edu.calculadorarmi.comum.RepositorioRemoto;
import br.edu.calculadorarmi.servidor.RepositorioImpl;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.concurrent.TimeUnit;

/** Testes executáveis com o JDK, sem bibliotecas externas. */
public final class TesteCalculadora {
    private static int verificacoes;

    public static void main(String[] args) throws Exception {
        testarOperacoes();
        testarProcessosRmi();
        System.out.println("OK: " + verificacoes + " verificações concluídas.");
    }

    private static void testarOperacoes() throws Exception {
        RepositorioImpl repo = new RepositorioImpl("Teste local");
        verificar(repo.getNome().equals("Teste local"), "nome");
        verificar(repo.getQuantidadeMetodos() == 12, "quantidade");
        MetodoInfo[] metodos = repo.listarMetodos();
        verificar(metodos.length == 12, "lista");
        for (int i = 0; i < metodos.length; i++) {
            verificar(metodos[i].getCodigo().equals(Integer.toString(i + 1)), "código " + (i + 1));
            verificar(!metodos[i].getNome().isEmpty() && !metodos[i].getDescricao().isEmpty()
                    && metodos[i].getParametros().length > 0, "metadados " + (i + 1));
        }
        igual(8, repo.executar("1", new double[] { 5, 3 }), "soma");
        igual(2, repo.executar("2", new double[] { 5, 3 }), "subtração");
        igual(15, repo.executar("3", new double[] { 5, 3 }), "multiplicação");
        igual(2.5, repo.executar("4", new double[] { 5, 2 }), "divisão");
        igual(8, repo.executar("5", new double[] { 2, 3 }), "potenciação");
        igual(4, repo.executar("6", new double[] { 16 }), "raiz");
        igual(50, repo.executar("7", new double[] { 200, 25 }), "porcentagem");
        igual(1, repo.executar("8", new double[] { 10, 3 }), "módulo");
        igual(7, repo.executar("9", new double[] { -7 }), "absoluto");
        igual(120, repo.executar("10", new double[] { 5 }), "fatorial");
        igual(9, repo.executar("11", new double[] { 4, 9 }), "máximo");
        igual(4, repo.executar("12", new double[] { 4, 9 }), "mínimo");
        igual(1, repo.executar("10", new double[] { 0 }), "zero fatorial");
        verificar(Double.isFinite(repo.executar("10", new double[] { 170 })), "limite fatorial");

        erro(repo, "4", new double[] { 1, 0 });
        erro(repo, "8", new double[] { 1, 0 });
        erro(repo, "6", new double[] { -1 });
        erro(repo, "10", new double[] { -1 });
        erro(repo, "10", new double[] { 1.5 });
        erro(repo, "10", new double[] { 171 });
        erro(repo, "5", new double[] { -1, 0.5 });
        erro(repo, "5", new double[] { 0, -1 });
        erro(repo, "1", new double[] { Double.NaN, 1 });
        erro(repo, "1", new double[] { Double.MAX_VALUE, Double.MAX_VALUE });
        erro(repo, "1", new double[] { 1 });
        erro(repo, "1", null);
        erro(repo, "99", new double[] { 1 });
    }

    private static void testarProcessosRmi() throws Exception {
        int[] portas = portasLivres();
        int[] portasA = { portas[0], portas[1] };
        int[] portasB = { portas[2], portas[3] };
        Process servidorA = iniciarServidor("Servidor A", portasA);
        Process servidorB = iniciarServidor("Servidor B", portasB);
        try {
            RepositorioRemoto a = aguardarServidor(portasA[0], servidorA);
            RepositorioRemoto b = aguardarServidor(portasB[0], servidorB);
            verificar(!(a instanceof RepositorioImpl) && !(b instanceof RepositorioImpl),
                    "referências obtidas do Registry são stubs, não implementações locais");
            verificar(a.getNome().equals("Servidor A"), "nome remoto A");
            verificar(b.getNome().equals("Servidor B"), "nome remoto B");
            verificar(a.getQuantidadeMetodos() == 12 && b.getQuantidadeMetodos() == 12, "catálogos remotos");
            verificar(a.listarMetodos().length == 12 && b.listarMetodos().length == 12, "listas remotas");
            testarMetodosExplicitosRemotos(a, b);
            igual(5, a.executar("1", new double[] { 2, 3 }), "chamada remota A");
            igual(9, b.executar("11", new double[] { 4, 9 }), "chamada remota B");
            try {
                a.executar("4", new double[] { 1, 0 });
                throw new AssertionError("Divisão remota por zero deveria falhar.");
            } catch (OperacaoInvalidaException esperado) {
                verificar(esperado.getMessage().contains("zero"), "erro de domínio transmitido via RMI");
            }
            verificar(servidorA.isAlive() && servidorB.isAlive(), "servidores independentes");

            testarClienteInterativo(portasA[0], portasB[0]);

            encerrar(servidorA);
            try {
                LocateRegistry.getRegistry("127.0.0.1", portasA[0]).list();
                throw new AssertionError("Registry indisponível deveria falhar");
            } catch (RemoteException esperado) {
                verificacoes++;
            }
            try {
                a.soma(2, 3);
                throw new AssertionError("Chamada explícita ao servidor parado deveria falhar.");
            } catch (RemoteException esperado) {
                verificacoes++;
            }
            igual(6, b.executar("3", new double[] { 2, 3 }), "segundo servidor continua disponível");
            igual(6, b.multiplicacao(2, 3), "método explícito do segundo servidor continua disponível");
            testarClienteAposFalha(portasA[0], portasB[0]);
        } finally {
            encerrar(servidorA);
            encerrar(servidorB);
        }
    }

    private static void testarMetodosExplicitosRemotos(RepositorioRemoto a, RepositorioRemoto b)
            throws Exception {
        igual(8, a.soma(5, 3), "RMI soma");
        igual(2, a.subtracao(5, 3), "RMI subtração");
        igual(15, a.multiplicacao(5, 3), "RMI multiplicação");
        igual(2.5, a.divisao(5, 2), "RMI divisão");
        igual(8, a.potenciacao(2, 3), "RMI potenciação");
        igual(4, a.raizQuadrada(16), "RMI raiz quadrada");
        igual(50, b.porcentagem(200, 25), "RMI porcentagem");
        igual(1, b.modulo(10, 3), "RMI módulo");
        igual(7, b.valorAbsoluto(-7), "RMI valor absoluto");
        igual(120, b.fatorial(5), "RMI fatorial");
        igual(9, b.maximo(4, 9), "RMI máximo");
        igual(4, b.minimo(4, 9), "RMI mínimo");

        try {
            a.divisao(1, 0);
            throw new AssertionError("Divisão explícita por zero deveria falhar.");
        } catch (OperacaoInvalidaException esperado) {
            verificar(esperado.getMessage().contains("zero"), "erro remoto em divisão explícita");
        }
        try {
            b.raizQuadrada(-1);
            throw new AssertionError("Raiz explícita negativa deveria falhar.");
        } catch (OperacaoInvalidaException esperado) {
            verificacoes++;
        }
        try {
            b.fatorial(1.5);
            throw new AssertionError("Fatorial explícito fracionário deveria falhar.");
        } catch (OperacaoInvalidaException esperado) {
            verificacoes++;
        }
    }

    private static void testarClienteInterativo(int portaA, int portaB) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(java(), "-Dfile.encoding=UTF-8", "-cp",
                System.getProperty("java.class.path"),
                "br.edu.calculadorarmi.cliente.ClienteCalculadora", "127.0.0.1", Integer.toString(portaA));
        pb.redirectErrorStream(true);
        Process cliente = pb.start();
        String entradas = "1\n2\n3\n4\n1\n2\n3\n5\n1\n127.0.0.1\n" + portaB
                + "\n1\n4\n11\n4\n9\n0\n";
        try (OutputStream stdin = cliente.getOutputStream()) {
            stdin.write(entradas.getBytes(StandardCharsets.UTF_8));
        }
        if (!cliente.waitFor(15, TimeUnit.SECONDS)) {
            cliente.destroyForcibly();
            throw new AssertionError("Cliente interativo não encerrou.");
        }
        String saida = new String(cliente.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        verificar(cliente.exitValue() == 0, "cliente encerra normalmente: " + saida);
        verificar(saida.contains("Repositório: Servidor A") && saida.contains("Repositório: Servidor B"),
                "cliente alterna servidores: " + saida);
        verificar(saida.contains("Resultado: 5.0") && saida.contains("Resultado: 9.0"),
                "cliente executa remotamente: " + saida);
    }

    private static void testarClienteAposFalha(int portaIndisponivel, int portaDisponivel) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(java(), "-Dfile.encoding=UTF-8", "-cp",
                System.getProperty("java.class.path"),
                "br.edu.calculadorarmi.cliente.ClienteCalculadora", "127.0.0.1",
                Integer.toString(portaIndisponivel));
        pb.redirectErrorStream(true);
        Process cliente = pb.start();
        String entradas = "1\n127.0.0.1\n" + portaDisponivel + "\n1\n0\n";
        try (OutputStream stdin = cliente.getOutputStream()) {
            stdin.write(entradas.getBytes(StandardCharsets.UTF_8));
        }
        if (!cliente.waitFor(15, TimeUnit.SECONDS)) {
            cliente.destroyForcibly();
            throw new AssertionError("Cliente não encerrou após falha de conexão.");
        }
        String saida = new String(cliente.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        verificar(cliente.exitValue() == 0, "cliente encerra após falha: " + saida);
        verificar(saida.contains("Não foi possível conectar") && saida.contains("Repositório: Servidor B"),
                "cliente reconecta após servidor indisponível: " + saida);
    }

    private static Process iniciarServidor(String nome, int[] portas) throws Exception {
        ProcessBuilder pb = new ProcessBuilder(java(), "-Dfile.encoding=UTF-8", "-cp",
                System.getProperty("java.class.path"), "br.edu.calculadorarmi.servidor.ServidorCalculadora",
                nome, "127.0.0.1", Integer.toString(portas[0]), Integer.toString(portas[1]));
        pb.redirectErrorStream(true);
        pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);
        return pb.start();
    }

    private static RepositorioRemoto aguardarServidor(int porta, Process processo) throws Exception {
        long limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        Exception ultima = null;
        while (System.nanoTime() < limite) {
            try {
                Registry registry = LocateRegistry.getRegistry("127.0.0.1", porta);
                return (RepositorioRemoto) registry.lookup(registry.list()[0]);
            } catch (Exception e) {
                ultima = e;
                if (!processo.isAlive()) break;
                Thread.sleep(100);
            }
        }
        throw new AssertionError("Servidor não iniciou na porta " + porta, ultima);
    }

    private static int[] portasLivres() throws Exception {
        try (ServerSocket a = new ServerSocket(0); ServerSocket b = new ServerSocket(0);
                ServerSocket c = new ServerSocket(0); ServerSocket d = new ServerSocket(0)) {
            return new int[] { a.getLocalPort(), b.getLocalPort(), c.getLocalPort(), d.getLocalPort() };
        }
    }

    private static String java() {
        return Paths.get(System.getProperty("java.home"), "bin", "java").toString();
    }

    private static void encerrar(Process processo) throws Exception {
        if (processo.isAlive()) processo.destroy();
        if (!processo.waitFor(5, TimeUnit.SECONDS)) {
            processo.destroyForcibly();
            processo.waitFor(5, TimeUnit.SECONDS);
        }
    }

    private static void erro(RepositorioImpl repo, String codigo, double[] parametros) throws Exception {
        try {
            repo.executar(codigo, parametros);
            throw new AssertionError("Esperava erro para método " + codigo);
        } catch (OperacaoInvalidaException esperado) {
            verificacoes++;
        }
    }

    private static void igual(double esperado, double atual, String descricao) {
        verificar(Math.abs(esperado - atual) < 1e-10, descricao + ": esperado " + esperado + ", obtido " + atual);
    }

    private static void verificar(boolean condicao, String descricao) {
        if (!condicao) throw new AssertionError(descricao);
        verificacoes++;
    }
}
