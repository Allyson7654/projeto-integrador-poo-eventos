package br.ifma.eventos.visao;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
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
import br.ifma.eventos.servico.AgendaCulturalService;

public class PainelCheckIn extends JPanel {

    private final AgendaCulturalService service;

    private final JComboBox<Evento> cmbEvento = new JComboBox<>();
    private final JTextField txtCodigoIngresso = new JTextField();
    private final JTextArea areaIngressosEvento = new JTextArea();

    public PainelCheckIn(AgendaCulturalService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Portaria — Validação de Check-in"));

        form.add(new JLabel("Evento em andamento:"));
        form.add(cmbEvento);

        form.add(new JLabel("Código do Ingresso:"));
        form.add(txtCodigoIngresso);

        JButton btnValidar = new JButton("Validar Entrada (Check-in)");
        JButton btnAtualizar = new JButton("Atualizar Lista");
        form.add(btnValidar);
        form.add(btnAtualizar);

        add(form, BorderLayout.NORTH);

        areaIngressosEvento.setEditable(false);
        areaIngressosEvento.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JScrollPane scroll = new JScrollPane(areaIngressosEvento);
        scroll.setBorder(BorderFactory.createTitledBorder("Ingressos do Evento Selecionado"));
        add(scroll, BorderLayout.CENTER);

        cmbEvento.addActionListener(e -> carregarIngressosDoEvento());
        btnValidar.addActionListener(e -> realizarCheckIn());
        btnAtualizar.addActionListener(e -> carregarIngressosDoEvento());

        atualizarDados();
    }

    private void realizarCheckIn() {
        try {
            Evento evento = (Evento) cmbEvento.getSelectedItem();
            if (evento == null) {
                JOptionPane.showMessageDialog(this, "Selecione um evento primeiro.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String codigo = txtCodigoIngresso.getText().trim();
            if (codigo.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Informe o código do ingresso.",
                        "Aviso", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Ingresso ingresso = service.realizarCheckIn(codigo, evento.getId());
            String setor = (ingresso.getSetor() != null) ? ingresso.getSetor().getNome() : "Sem setor";

            JOptionPane.showMessageDialog(this, String.format(
                    "Check-in realizado com sucesso!\nParticipante: %s\nTipo: %s | Setor: %s",
                    ingresso.getParticipante().getNome(), ingresso.getTipoIngresso(), setor));

            txtCodigoIngresso.setText("");
            carregarIngressosDoEvento();
        } catch (RegraNegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Check-in Recusado", JOptionPane.WARNING_MESSAGE);
        } catch (PersistenciaException ex) {
            JOptionPane.showMessageDialog(this, "Erro no banco: " + ex.getMessage(),
                    "Erro de Persistência", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarIngressosDoEvento() {
        Evento evento = (Evento) cmbEvento.getSelectedItem();
        if (evento == null) {
            areaIngressosEvento.setText("Nenhum evento selecionado.");
            return;
        }

        try {
            List<Ingresso> ingressos = service.listarIngressosPorEvento(evento.getId());
            StringBuilder sb = new StringBuilder();
            if (ingressos.isEmpty()) {
                sb.append("Nenhum ingresso vendido para este evento ainda.");
            } else {
                for (Ingresso ing : ingressos) {
                    String setor = (ing.getSetor() != null) ? ing.getSetor().getNome() : "Sem setor";
                    sb.append(String.format("Código: %s | Status: %-9s | Tipo: %-8s | Participante: %s (%s)\n",
                            ing.getCodigo(), ing.getStatus(), ing.getTipoIngresso(),
                            ing.getParticipante().getNome(), setor));
                }
            }
            areaIngressosEvento.setText(sb.toString());
        } catch (PersistenciaException ex) {
            areaIngressosEvento.setText("Erro ao carregar ingressos: " + ex.getMessage());
        }
    }

    public void atualizarDados() {
        try {
            cmbEvento.removeAllItems();
            for (Evento e : service.listarEventos()) {
                cmbEvento.addItem(e);
            }
            carregarIngressosDoEvento();
        } catch (PersistenciaException ex) {
            areaIngressosEvento.setText("Erro ao carregar eventos: " + ex.getMessage());
        }
    }
}