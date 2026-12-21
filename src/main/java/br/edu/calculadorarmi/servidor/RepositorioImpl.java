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
}
