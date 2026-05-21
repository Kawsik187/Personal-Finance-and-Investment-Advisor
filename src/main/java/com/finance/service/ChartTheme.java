package com.finance.service;

import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.Plot;
import org.jfree.chart.renderer.category.BarRenderer;

import java.awt.*;

public class ChartTheme {
    public static void applyTheme(JFreeChart chart) {
        // Dark Theme Colors
        Color backgroundColor = new Color(60, 63, 65); // JFreechart doesn't transparent well always, match FlatLaf
        Color foregroundColor = Color.WHITE;
        Color gridColor = new Color(100, 100, 100);

        // Chart Background
        chart.setBackgroundPaint(backgroundColor);
        chart.getTitle().setPaint(foregroundColor);

        Plot plot = chart.getPlot();
        plot.setBackgroundPaint(backgroundColor);
        plot.setOutlinePaint(null);

        if (plot instanceof CategoryPlot) {
            CategoryPlot categoryPlot = (CategoryPlot) plot;
            categoryPlot.setDomainGridlinePaint(gridColor);
            categoryPlot.setRangeGridlinePaint(gridColor);

            // Axes
            categoryPlot.getDomainAxis().setLabelPaint(foregroundColor);
            categoryPlot.getDomainAxis().setTickLabelPaint(foregroundColor);
            categoryPlot.getRangeAxis().setLabelPaint(foregroundColor);
            categoryPlot.getRangeAxis().setTickLabelPaint(foregroundColor);

            // Renderer (Bars)
            BarRenderer renderer = (BarRenderer) categoryPlot.getRenderer();
            renderer.setSeriesPaint(0, new Color(76, 175, 80)); // Green for Income
            renderer.setSeriesPaint(1, new Color(244, 67, 54)); // Red for Expense
        } else if (plot instanceof PiePlot) {
            PiePlot piePlot = (PiePlot) plot;
            piePlot.setLabelPaint(foregroundColor);
            piePlot.setBackgroundPaint(backgroundColor);
            // Optional: Remove shadow
            piePlot.setShadowPaint(null);
        }
    }
}
