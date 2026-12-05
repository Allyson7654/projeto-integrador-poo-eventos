package br.ifma.eventos.modelo;
import br.ifma.eventos.excecao.RegraNegocioException;
import java.util.ArrayList;
import java.util.List;

public class Local {

    private int id;
    private String nome;
    private String endereco;
    private int capacidadeTotal;
    private List<Setor> setores = new ArrayList<>();

    public Local(String nome, String endereco, int capacidadeTotal) {
        setNome(nome);
        setEndereco(endereco);
        setCapacidadeTotal(capacidadeTotal);
    }

    public Local(int id, String nome, String endereco, int capacidadeTotal) {
        this.id = id;
        setNome(nome);
        setEndereco(endereco);
        setCapacidadeTotal(capacidadeTotal);
        this.setores = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new RegraNegocioException("O nome do local não pode ser vazio.");
        }
        this.nome = nome;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        if (endereco == null || endereco.trim().isEmpty()) {
            throw new RegraNegocioException("O endereço do local não pode ser vazio.");
        }
        this.endereco = endereco;
    }

    public int getCapacidadeTotal() {
        return capacidadeTotal;
    }

    public void setCapacidadeTotal(int capacidadeTotal) {
        if (capacidadeTotal <= 0) {
            throw new RegraNegocioException("A capacidade total do local deve ser maior que zero.");
        }
        this.capacidadeTotal = capacidadeTotal;
    }

    public List<Setor> getSetores() {
        return setores;
    }


    public void adicionarSetor(String nome, int capacidade, double adicionalPreco) {
        int somaCapacidades = 0;
        for (Setor setor : this.setores) {
            somaCapacidades += setor.getCapacidade();
        }
        if (somaCapacidades + capacidade > this.capacidadeTotal) {
            throw new RegraNegocioException("A soma das capacidades dos setores não pode exceder a capacidade total do local.");
        }    
    
        Setor novoSetor = new Setor(nome, capacidade, adicionalPreco);
        this.setores.add(novoSetor);
    }
    public void adicionarSetor(Setor setor) {
    if (setor == null) {
        throw new RegraNegocioException("O setor não pode ser nulo.");
    }
    int somaCapacidades = 0;
    for (Setor s : this.setores) {
        somaCapacidades += s.getCapacidade();
    }
    if (somaCapacidades + setor.getCapacidade() > this.capacidadeTotal) {
        throw new RegraNegocioException("A soma das capacidades dos setores não pode exceder a capacidade total do local.");
    }
    this.setores.add(setor);
}

    public String toString() {
        return nome + " (Capacidade: " + capacidadeTotal + ")";
    }

}
