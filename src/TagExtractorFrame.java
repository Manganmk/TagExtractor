import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class TagExtractorFrame extends JFrame
{
    private TagExtractor extractor = new TagExtractor();
    private File textFile;
    private File stopWordFile;

    private JPanel mainPanel;
    private JPanel filePanel;
    private JPanel tagPanel;
    private JPanel bottomPanel;

    private JLabel titleLabel;
    private JTextField textFileField;
    private JTextField stopWordField;
    private JTextArea tagArea;
    private JScrollPane tagScroller;
    private JLabel statusLabel;

    private JButton chooseTextButton;
    private JButton chooseStopButton;
    private JButton extractButton;
    private JButton saveButton;
    private JButton quitButton;

    private JFileChooser chooser = new JFileChooser(new File(System.getProperty("user.dir")));

    private Font titleFont = new Font("SansSerif", Font.BOLD, 32);
    private Font labelFont = new Font("SansSerif", Font.BOLD, 15);
    private Font buttonFont = new Font("SansSerif", Font.BOLD, 15);
    private Font tagFont = new Font("Monospaced", Font.PLAIN, 15);

    public TagExtractorFrame()
    {
        chooser.setFileFilter(new FileNameExtensionFilter("Text files (*.txt)", "txt"));

        mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        titleLabel = new JLabel("Tag Extractor", JLabel.CENTER);
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(new Color(30, 80, 140));
        topPanel.add(titleLabel, BorderLayout.NORTH);

        createFilePanel();
        topPanel.add(filePanel, BorderLayout.CENTER);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        createTagPanel();
        mainPanel.add(tagPanel, BorderLayout.CENTER);

        createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);

        setSize(900, 750);
        setLocationRelativeTo(null);
    }

    private void createFilePanel()
    {
        filePanel = new JPanel(new GridLayout(2, 1, 5, 5));
        filePanel.setBorder(BorderFactory.createTitledBorder("Files"));

        textFileField = makeNameField("No text file chosen");
        chooseTextButton = makeButton("Choose Text File");
        chooseTextButton.addActionListener(e -> chooseTextFile());
        filePanel.add(makeFileRow("Text file:", textFileField, chooseTextButton));

        stopWordField = makeNameField("No stop word file chosen");
        chooseStopButton = makeButton("Choose Stop Words");
        chooseStopButton.addActionListener(e -> chooseStopWordFile());
        filePanel.add(makeFileRow("Stop word file:", stopWordField, chooseStopButton));
    }

    private JPanel makeFileRow(String labelText, JTextField field, JButton button)
    {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        JLabel label = new JLabel(labelText);
        label.setFont(labelFont);
        label.setPreferredSize(new Dimension(130, 30));
        row.add(label, BorderLayout.WEST);
        row.add(field, BorderLayout.CENTER);
        button.setPreferredSize(new Dimension(200, 34));
        row.add(button, BorderLayout.EAST);
        return row;
    }

    private JTextField makeNameField(String text)
    {
        JTextField field = new JTextField(text);
        field.setEditable(false);
        field.setFont(labelFont);
        return field;
    }

    private JButton makeButton(String text)
    {
        JButton button = new JButton(text);
        button.setFont(buttonFont);
        return button;
    }

    private void createTagPanel()
    {
        tagPanel = new JPanel(new BorderLayout());
        tagPanel.setBorder(BorderFactory.createTitledBorder("Tags and Frequencies"));

        tagArea = new JTextArea();
        tagArea.setEditable(false);
        tagArea.setFont(tagFont);
        tagArea.setText("Choose a text file and a stop word file, then click Extract Tags.");

        tagScroller = new JScrollPane(tagArea);
        tagPanel.add(tagScroller, BorderLayout.CENTER);
    }

    private void createBottomPanel()
    {
        bottomPanel = new JPanel(new BorderLayout(5, 5));

        statusLabel = new JLabel(" ", JLabel.CENTER);
        statusLabel.setFont(labelFont);
        bottomPanel.add(statusLabel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        extractButton = makeButton("Extract Tags");
        saveButton = makeButton("Save Tags");
        quitButton = makeButton("Quit");

        extractButton.addActionListener(e -> extractTags());
        saveButton.addActionListener(e -> saveTags());
        quitButton.addActionListener(e -> confirmQuit());

        saveButton.setEnabled(false);

        buttonPanel.add(extractButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(quitButton);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
    }

    private void chooseTextFile()
    {
        chooser.setDialogTitle("Choose a text file to extract tags from");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
        {
            textFile = chooser.getSelectedFile();
            textFileField.setText(textFile.getName());
            saveButton.setEnabled(false);
            statusLabel.setText("Text file chosen: " + textFile.getName());
        }
    }

    private void chooseStopWordFile()
    {
        chooser.setDialogTitle("Choose a stop word file");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
        {
            File chosen = chooser.getSelectedFile();
            try
            {
                extractor.loadStopWords(chosen);
                stopWordFile = chosen;
                stopWordField.setText(stopWordFile.getName());
                saveButton.setEnabled(false);
                statusLabel.setText("Loaded " + extractor.getStopWordCount() + " stop words");
            }
            catch (IOException ex)
            {
                showError("Could not read the stop word file:\n" + ex.getMessage());
            }
        }
    }

    private void extractTags()
    {
        if (textFile == null || stopWordFile == null)
        {
            showError("Please choose both a text file and a stop word file first.");
            return;
        }

        try
        {
            extractor.loadStopWords(stopWordFile);
            extractor.extractTags(textFile);
        }
        catch (IOException ex)
        {
            showError("Could not read the file:\n" + ex.getMessage());
            return;
        }

        List<Map.Entry<String, Integer>> sorted = extractor.getTagsByFrequency();
        StringBuilder text = new StringBuilder();
        text.append("Tags from: ").append(textFile.getName()).append("\n");
        text.append(String.format("%-20s %s%n", "TAG", "FREQUENCY"));
        text.append("------------------------------\n");
        for (Map.Entry<String, Integer> entry : sorted)
        {
            text.append(String.format("%-20s %d%n", entry.getKey(), entry.getValue()));
        }

        tagArea.setText(text.toString());
        tagArea.setCaretPosition(0);
        saveButton.setEnabled(true);
        statusLabel.setText("Words scanned: " + extractor.getTotalWords()
                + "   Stop words removed: " + extractor.getStopWordsRemoved()
                + "   Unique tags: " + extractor.getTags().size());
    }

    private void saveTags()
    {
        String baseName = textFile.getName().replaceFirst("\\.[^.]*$", "");
        chooser.setDialogTitle("Save the tags");
        chooser.setSelectedFile(new File(chooser.getCurrentDirectory(), baseName + "_tags.txt"));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
        {
            return;
        }

        File outFile = chooser.getSelectedFile();
        if (!outFile.getName().toLowerCase().endsWith(".txt"))
        {
            outFile = new File(outFile.getParentFile(), outFile.getName() + ".txt");
        }

        if (outFile.exists())
        {
            int answer = JOptionPane.showConfirmDialog(this,
                    outFile.getName() + " already exists. Replace it?",
                    "Replace File", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION)
            {
                return;
            }
        }

        try
        {
            extractor.saveTags(outFile, textFile.getName());
            statusLabel.setText("Saved " + extractor.getTags().size() + " tags to " + outFile.getName());
            JOptionPane.showMessageDialog(this, "Tags saved to:\n" + outFile.getName(),
                    "Saved", JOptionPane.INFORMATION_MESSAGE);
        }
        catch (IOException ex)
        {
            showError("Could not save the file:\n" + ex.getMessage());
        }
    }

    private void confirmQuit()
    {
        int answer = JOptionPane.showConfirmDialog(this, "Are you sure you want to quit?",
                "Quit", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION)
        {
            System.exit(0);
        }
    }

    private void showError(String message)
    {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
