package br.edu.calculadorarmi.comum;

import java.io.Serializable;
import java.util.Arrays;

/** Metadados enviados por valor ao cliente por meio do RMI. */
public final class MetodoInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final String nome;
    private final String descricao;
    private final String[] parametros;

    public MetodoInfo(String codigo, String nome, String descricao, String... parametros) {
        this.codigo = codigo;
        this.nome = nome;
        this.descricao = descricao;
        this.parametros = Arrays.copyOf(parametros, parametros.length);
    }

    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public String[] getParametros() { return Arrays.copyOf(parametros, parametros.length); }
}
