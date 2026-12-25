package com.marrybye.retromcrenewed.migrator;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.TransferHandler;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import com.marrybye.retromcrenewed.migrator.WorldMigrator.Log;

/** The window into which worlds are dropped. */
final class Window extends TransferHandler implements Log {

    private static final long serialVersionUID = 1L;

    private final transient Table table;
    private final JTextArea text = new JTextArea();
    private final JProgressBar progress = new JProgressBar();
    private final JButton choose = new JButton(Messages.get("choose"));
    private boolean working;

    private Window(Table table) {
        this.table = table;
        JFrame frame = new JFrame(Messages.get("title"));
        JLabel hint = new JLabel(Messages.get("hint"), SwingConstants.CENTER);
        hint.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        this.text.setEditable(false);
        this.text.setLineWrap(true);
        this.text.setWrapStyleWord(true);
        this.text.setMargin(new Insets(8, 8, 8, 8));
        this.text.setTransferHandler(this);
        this.choose.addActionListener(event -> this.choose(frame));
        JPanel bottom = new JPanel(new BorderLayout(8, 0));
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        bottom.add(this.progress, BorderLayout.CENTER);
        bottom.add(this.choose, BorderLayout.EAST);
        JPanel content = new JPanel(new BorderLayout());
        content.add(hint, BorderLayout.NORTH);
        content.add(new JScrollPane(this.text), BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        content.setPreferredSize(new Dimension(560, 360));
        content.setTransferHandler(this);
        frame.setContentPane(content);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    static void open(Table table) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
                // The look of Java works, too.
            }
            new Window(table);
        });
    }

    private void choose(JFrame frame) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        chooser.setMultiSelectionEnabled(true);
        if (chooser.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION)
            this.start(Arrays.asList(chooser.getSelectedFiles()));
    }

    @Override
    public boolean canImport(TransferSupport support) {
        return !this.working && support.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
    }

    @Override
    @SuppressWarnings("unchecked")
    public boolean importData(TransferSupport support) {
        if (!this.canImport(support)) return false;
        try {
            this.start(
                (List<File>) support.getTransferable()
                    .getTransferData(DataFlavor.javaFileListFlavor));
            return true;
        } catch (UnsupportedFlavorException | IOException e) {
            return false;
        }
    }

    private void start(List<File> files) {
        this.setWorking(true);
        new Thread(() -> {
            Archive archive = new Archive(this.table, this);
            for (File file : files) {
                this.println(file.getPath());
                try {
                    Path result = archive.convert(file.toPath());
                    this.println(result == null ? Messages.get("nothing") : Messages.get("result", result));
                } catch (IOException | RuntimeException e) {
                    this.println(Messages.get("failed", e.getMessage()));
                }
                this.println("");
            }
            SwingUtilities.invokeLater(() -> this.setWorking(false));
        }, "Migrator").start();
    }

    private void setWorking(boolean working) {
        this.working = working;
        this.choose.setEnabled(!working);
        this.progress.setIndeterminate(working);
    }

    private void println(String line) {
        SwingUtilities.invokeLater(() -> {
            this.text.append(line + "\n");
            this.text.setCaretPosition(
                this.text.getDocument()
                    .getLength());
        });
    }

    @Override
    public void print(String key, Object... values) {
        this.println(Messages.get(key, values));
    }

    @Override
    public void setProgress(int done, int all) {
        SwingUtilities.invokeLater(() -> {
            this.progress.setIndeterminate(done == all);
            this.progress.setMaximum(all);
            this.progress.setValue(done);
        });
    }
}
