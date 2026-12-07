package br.ifma.eventos.visao;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import br.ifma.eventos.excecao.PersistenciaException;
import br.ifma.eventos.excecao.RegraNegocioException;
import br.ifma.eventos.modelo.Evento;
import br.ifma.eventos.modelo.Ingresso;
import br.ifma.eventos.modelo.Participante;
import br.ifma.eventos.modelo.Setor;
import br.ifma.eventos.servico.AgendaCulturalService;

public class PainelBilheteria extends JPanel {

    private final AgendaCulturalService service;

    private final JTextField txtNomePart = new JTextField();
    private final JTextField txtCpfPart = new JTextField();
    private final JTextField txtIdadePart = new JTextField();

    private final JComboBox<Evento> cmbEvento = new JComboBox<>();
    private final JComboBox<Participante> cmbParticipante = new JComboBox<>();
    private final JComboBox<Setor> cmbSetor = new JComboBox<>();
    private final JComboBox<String> cmbTipoIngresso = new JComboBox<>(new String[] { "INTEIRA", "MEIA", "CORTESIA" });

    private final JTextField txtCodigoCancelar = new JTextField(15);

    private final JTextArea areaIngressos = new JTextArea();

    public PainelBilheteria(AgendaCulturalService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel painelSuperior = new JPanel(new GridLayout(1, 2, 10, 10));

        JPanel formParticipante = new JPanel(new GridLayout(4, 2, 5, 5));
        formParticipante.setBorder(BorderFactory.createTitledBorder("Novo Participante (Comprador)"));
        formParticipante.add(new JLabel("Nome:"));
        formParticipante.add(txtNomePart);
        formParticipante.add(new JLabel("CPF:"));
        formParticipante.add(txtCpfPart);
        formParticipante.add(new JLabel("Idade:"));
        formParticipante.add(txtIdadePart);

        JButton btnCadastrarPart = new JButton("Cadastrar Participante");
        JButton btnLimparPart = new JButton("Limpar");
        formParticipante.add(btnCadastrarPart);
        formParticipante.add(btnLimparPart);

        JPanel formVenda = new JPanel(new GridLayout(5, 2, 5, 5));
        formVenda.setBorder(BorderFactory.createTitledBorder("Vender Ingresso"));
        formVenda.add(new JLabel("Evento:"));
        formVenda.add(cmbEvento);
        formVenda.add(new JLabel("Participante:"));
        formVenda.add(cmbParticipante);
        formVenda.add(new JLabel("Setor (se houver):"));
        formVenda.add(cmbSetor);
        formVenda.add(new JLabel("Tipo de Ingresso:"));
        formVenda.add(cmbTipoIngresso);

        JButton btnVender = new JButton("Vender Ingresso");
        formVenda.add(new JLabel(""));
        formVenda.add(btnVender);

        painelSuperior.add(formParticipante);
        painelSuperior.add(formVenda);

        JPanel painelCancelar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelCancelar.setBorder(BorderFactory.createTitledBorder("Cancelar Ingresso e Calcular Reembolso"));
        painelCancelar.add(new JLabel("Código do Ingresso:"));
        painelCancelar.add(txtCodigoCancelar);
        JButton btnCancelarIngresso = new JButton("Cancelar Ingresso");
        painelCancelar.add(btnCancelarIngresso);

        JPanel topo = new JPanel(new BorderLayout(5, 5));
        topo.add(painelSuperior, BorderLayout.CENTER);
        topo.add(painelCancelar, BorderLayout.SOUTH);
        add(topo, BorderLayout.NORTH);

        areaIngressos.setEditable(false);
        areaIngressos.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(areaIngressos);
        scroll.setBorder(BorderFactory.createTitledBorder("Ingressos Emitidos"));
        add(scroll, BorderLayout.CENTER);

        cmbEvento.addActionListener(e -> atualizarSetoresDoEvento());
        btnCadastrarPart.addActionListener(e -> cadastrarParticipante());
        btnLimparPart.addActionListener(e -> {
            txtNomePart.setText("");
            txtCpfPart.setText("");
            txtIdadePart.setText("");
        });
        btnVender.addActionListener(e -> venderIngresso());
        btnCancelarIngresso.addActionListener(e -> cancelarIngresso());

        atualizarDados();
    }

    private void atualizarSetoresDoEvento() {
        cmbSetor.removeAllItems();
        Evento evento = (Evento) cmbEvento.getSelectedItem();
        if (evento != null && evento.getLocal() != null) {
            List<Setor> setores = evento.getLocal().getSetores();
            for (Setor s : setores) {
                cmbSetor.addItem(s);
            }
            cmbSetor.setEnabled(!setores.isEmpty());
        } else {
            cmbSetor.setEnabled(false);
        }
    }

    private void cadastrarParticipante() {
        try {
            String nome = txtNomePart.getText();
            String cpf = txtCpfPart.getText();
            int idade = Integer.parseInt(txtIdadePart.getText().trim());

            Participante participante = new Participante(nome, cpf, idade);
            service.cadastrarParticipante(participante);

            JOptionPane.showMessageDialog(this, "Participante cadastrado com sucesso!");
            txtNomePart.setText("");
            txtCpfPart.setText("");
            txtIdadePart.setText("");
            atualizarDados();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Informe um número inteiro válido para a idade.",
                    "Erro de Entrada", JOptionPane.WARNING_MESSAGE);
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Regra de Negócio", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, "Erro no banco: " + ex.getMessage(),
                    "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void venderIngresso() {
        try {
            Evento evento = (Evento) cmbEvento.getSelectedItem();
            Participante participante = (Participante) cmbParticipante.getSelectedItem();
            if (evento == null || participante == null) {
                JOptionPane.showMessageDialog(this, "Selecione um evento e um participante para vender o ingresso.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Setor setor = (Setor) cmbSetor.getSelectedItem();
            Integer setorId = (setor != null) ? setor.getId() : null;
            String tipo = (String) cmbTipoIngresso.getSelectedItem();

            Ingresso ingresso = service.venderIngresso(evento.getId(), participante.getId(), setorId, tipo);

            JOptionPane.showMessageDialog(this, String.format(
                    "Ingresso vendido com sucesso!\nCódigo: %s\nTipo: %s\nPreço Final: R$ %.2f",
                    ingresso.getCodigo(), ingresso.getTipoIngresso(), ingresso.calcularPreco()));
            atualizarDados();
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Regra de Negócio", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, "Erro no banco: " + ex.getMessage(),
                    "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cancelarIngresso() {
        try {
            String codigo = txtCodigoCancelar.getText().trim();
            if (codigo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe o código do ingresso para cancelar.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double reembolso = service.cancelarIngresso(codigo, LocalDateTime.now());
            JOptionPane.showMessageDialog(this, String.format(
                    "Ingresso %s cancelado com sucesso!\nValor do Reembolso: R$ %.2f", codigo, reembolso));
            txtCodigoCancelar.setText("");
            atualizarDados();
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Regra de Negócio", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, "Erro no banco: " + ex.getMessage(),
                    "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void atualizarDados() {
        try {
            cmbEvento.removeAllItems();
            for (Evento e : service.listarEventos()) {
                cmbEvento.addItem(e);
            }

            cmbParticipante.removeAllItems();
            for (Participante p : service.listarParticipantes()) {
                cmbParticipante.addItem(p);
            }

            atualizarSetoresDoEvento();

            List<Ingresso> ingressos = service.listarTodosIngressos();
            StringBuilder sb = new StringBuilder();
            if (ingressos.isEmpty()) {
                sb.append("Nenhum ingresso emitido ainda.");
            } else {
                for (Ingresso ing : ingressos) {
                    String nomeSetor = (ing.getSetor() != null) ? ing.getSetor().getNome() : "Sem setor";
                    sb.append(String.format("Código: %s | Tipo: %-8s | Status: %-9s | Preço: R$ %.2f",
                            ing.getCodigo(), ing.getTipoIngresso(), ing.getStatus(), ing.calcularPreco()));
                    if (Ingresso.STATUS_CANCELADO.equals(ing.getStatus())) {
                        sb.append(String.format(" | Reembolso: R$ %.2f", ing.getValorReembolso()));
                    }
                    sb.append(String.format("\n    -> Evento: %s | Participante: %s | Setor: %s\n\n",
                            ing.getEvento().getTitulo(), ing.getParticipante().getNome(), nomeSetor));
                }
            }
            areaIngressos.setText(sb.toString());
        } catch (PersistenciaException ex) {
            areaIngressos.setText("Erro ao carregar dados da bilheteria: " + ex.getMessage());
        }
    }
}
