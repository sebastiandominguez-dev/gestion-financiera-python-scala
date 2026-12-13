package vista;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class VistaReporte {
    public JTabbedPane tabbedPane1;
    public JPanel panel1;
    public JComboBox<String> cmbMesEstadoFinanciero;
    public JComboBox<String> cmbAnioEstadoFinanciero;
    public JLabel lblBalanceIngresosGastos;
    public JLabel lblRubroIngresoAlto;
    public JLabel lblRubroEgresoAlto;
    public JPanel panelGraficoPastel;
    public JPanel panelGraficoLineas;
    public JComboBox<String> cmbAnioPreVsEj;
    public JTable tablaComparativoValores;
    public JPanel panelGraficoComparativo;
    public JComboBox<String> cmbAnioFlujoCajaMensual;
    public JLabel lblResumenFlujo;
    public JTable tablaResumenMensual;
    public JPanel panelGraficoFlujoMensual;
    public JSplitPane splitPane;
    public JSplitPane splitPane1;
    public JSplitPane splitPane2;

    public void mostrarGraficoTorta(JPanel panel, Map<String, Double> datos, String titulo) {
        DefaultPieDataset dataset = new DefaultPieDataset();
        for (Map.Entry<String, Double> entry : datos.entrySet()) {
            dataset.setValue(entry.getKey(), entry.getValue());
        }

        JFreeChart chart = ChartFactory.createPieChart(titulo, dataset, true, true, false);
        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setLabelFont(new Font("SansSerif", Font.PLAIN, 12));
        plot.setBackgroundPaint(Color.WHITE);

        panel.removeAll();
        panel.setLayout(new BorderLayout());
        panel.add(new ChartPanel(chart), BorderLayout.CENTER);
        panel.revalidate();
        panel.repaint();
    }
}
