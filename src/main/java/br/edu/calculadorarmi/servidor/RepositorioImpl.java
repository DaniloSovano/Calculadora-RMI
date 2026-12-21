package br.edu.calculadorarmi.servidor;

import br.edu.calculadorarmi.comum.MetodoInfo;
import br.edu.calculadorarmi.comum.OperacaoInvalidaException;
import br.edu.calculadorarmi.comum.RepositorioRemoto;

/** Objeto exportado pelo RMI. Todas as consultas e contas passam por ele. */
public final class RepositorioImpl implements RepositorioRemoto {
    private final String nome;
    private final OperacoesMatematicas operacoes = new OperacoesMatematicas();

    public RepositorioImpl(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do repositório não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    @Override public String getNome() { return nome; }
    @Override public int getQuantidadeMetodos() { return operacoes.quantidade(); }
    @Override public MetodoInfo[] listarMetodos() { return operacoes.listar(); }
    @Override public double executar(String codigo, double[] parametros) throws OperacaoInvalidaException {
        return operacoes.executar(codigo, parametros);
    }

    // A chamada ao stub é remota; no servidor, ambos os caminhos usam as mesmas validações.
    @Override public double soma(double a, double b) throws OperacaoInvalidaException {
        return executar("1", new double[] { a, b });
    }

    @Override public double subtracao(double a, double b) throws OperacaoInvalidaException {
        return executar("2", new double[] { a, b });
    }

    @Override public double multiplicacao(double a, double b) throws OperacaoInvalidaException {
        return executar("3", new double[] { a, b });
    }

    @Override public double divisao(double dividendo, double divisor) throws OperacaoInvalidaException {
        return executar("4", new double[] { dividendo, divisor });
    }

    @Override public double potenciacao(double base, double expoente) throws OperacaoInvalidaException {
        return executar("5", new double[] { base, expoente });
    }

    @Override public double raizQuadrada(double valor) throws OperacaoInvalidaException {
        return executar("6", new double[] { valor });
    }

    @Override public double porcentagem(double valor, double taxa) throws OperacaoInvalidaException {
        return executar("7", new double[] { valor, taxa });
    }

    @Override public double modulo(double dividendo, double divisor) throws OperacaoInvalidaException {
        return executar("8", new double[] { dividendo, divisor });
    }

    @Override public double valorAbsoluto(double valor) throws OperacaoInvalidaException {
        return executar("9", new double[] { valor });
    }

    @Override public double fatorial(double valor) throws OperacaoInvalidaException {
        return executar("10", new double[] { valor });
    }

    @Override public double maximo(double a, double b) throws OperacaoInvalidaException {
        return executar("11", new double[] { a, b });
    }

    @Override public double minimo(double a, double b) throws OperacaoInvalidaException {
        return executar("12", new double[] { a, b });
    }
}
