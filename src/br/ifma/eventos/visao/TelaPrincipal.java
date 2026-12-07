package br.ifma.eventos.visao;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import br.ifma.eventos.excecao.PersistenciaException;
import br.ifma.eventos.persistencia.ConexaoSQLite;
import br.ifma.eventos.servico.AgendaCulturalService;

public class TelaPrincipal extends JFrame {

    public TelaPrincipal(AgendaCulturalService service) {
        super("Agenda Cultural - Gestão de Eventos e Ingressos (IFMA)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 680);
        setLocationRelativeTo(null);

        PainelLocais painelLocais = new PainelLocais(service);
        PainelEventos painelEventos = new PainelEventos(service);
        PainelBilheteria painelBilheteria = new PainelBilheteria(service);
        PainelCheckIn painelCheckIn = new PainelCheckIn(service);
        PainelRelatorios painelRelatorios = new PainelRelatorios(service);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("1. Locais e Setores", painelLocais);
        abas.addTab("2. Eventos", painelEventos);
        abas.addTab("3. Bilheteria", painelBilheteria);
        abas.addTab("4. Check-in (Portaria)", painelCheckIn);
        abas.addTab("5. Relatórios", painelRelatorios);

        abas.addChangeListener(e -> {
            int indice = abas.getSelectedIndex();
            switch (indice) {
                case 0:
                    painelLocais.atualizarDados();
                    break;
                case 1:
                    painelEventos.atualizarDados();
                    break;
                case 2:
                    painelBilheteria.atualizarDados();
                    break;
                case 3:
                    painelCheckIn.atualizarDados();
                    break;
                case 4:
                    painelRelatorios.atualizarDados();
                    break;
                default:
                    break;
            }
        });

        add(abas);
    }
    
    public static void main(String[] args) {
        
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {

        }

        SwingUtilities.invokeLater(() -> {
            try {
                ConexaoSQLite.inicializarBanco();
                AgendaCulturalService service = new AgendaCulturalService();
                TelaPrincipal tela = new TelaPrincipal(service);
                tela.setVisible(true);
            } catch (PersistenciaException ex) {
                JOptionPane.showMessageDialog(null, "Não foi possivel inicializar a base de dados:\n" + ex.getMessage(), "Erro Crítico", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
