package software.ulpgc.kata6.app;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import software.ulpgc.kata6.architecture.viewmodel.Histogram;

import javax.swing.*;

public class MainFrame extends JFrame {
    public static MainFrame create() {return new MainFrame();}

    private MainFrame() {
        this.setTitle("Histogram");
        this.setSize(800, 600);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setLocationRelativeTo(null);
    }

    public MainFrame display( Histogram histogram) {
        this.getContentPane().add(chartPanelWith(histogram));
        return this;
    }

    private ChartPanel chartPanelWith(Histogram histogram) {
        return new ChartPanel(chartFor(histogram));
    }

    private JFreeChart chartFor(Histogram histogram) {
        return ChartFactory.createHistogram(
                histogram.title(),
                histogram.x(),
                histogram.y(),
                dataseof(histogram)
        );
    }

    private XYSeriesCollection dataseof(Histogram histogram) {
        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(seriesOf(histogram));
        return dataset;
    }

    private XYSeries seriesOf(Histogram histogram) {
        XYSeries series = new  XYSeries(histogram.legend());
        histogram.forEach(b -> series.add((double) b , histogram.count(b)));
        return series;
    }
}
