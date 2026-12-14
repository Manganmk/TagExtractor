import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class TagExtractor
{
    private Set<String> stopWords = new TreeSet<>();
    private Map<String, Integer> tags = new TreeMap<>();
    private int totalWords = 0;
    private int stopWordsRemoved = 0;

    public void loadStopWords(File file) throws IOException
    {
        stopWords.clear();
        try (Scanner in = new Scanner(file, StandardCharsets.UTF_8))
        {
            while (in.hasNextLine())
            {
                String word = clean(in.nextLine());
                if (!word.isEmpty())
                {
                    stopWords.add(word);
                }
            }
        }
    }

    public void extractTags(File file) throws IOException
    {
        tags.clear();
        totalWords = 0;
        stopWordsRemoved = 0;

        try (Scanner in = new Scanner(file, StandardCharsets.UTF_8))
        {
            in.useDelimiter("[^\\p{L}'\u2019]+");
            while (in.hasNext())
            {
                String word = clean(in.next());
                if (word.isEmpty())
                {
                    continue;
                }

                totalWords++;
                if (stopWords.contains(word))
                {
                    stopWordsRemoved++;
                }
                else
                {
                    tags.put(word, tags.getOrDefault(word, 0) + 1);
                }
            }
        }
    }

    public static String clean(String text)
    {
        StringBuilder letters = new StringBuilder();
        for (int i = 0; i < text.length(); i++)
        {
            char c = text.charAt(i);
            if (Character.isLetter(c))
            {
                letters.append(c);
            }
        }
        return letters.toString().toLowerCase();
    }

    public int getStopWordCount()
    {
        return stopWords.size();
    }

    public Map<String, Integer> getTags()
    {
        return tags;
    }

    public int getTotalWords()
    {
        return totalWords;
    }

    public int getStopWordsRemoved()
    {
        return stopWordsRemoved;
    }

    public List<Map.Entry<String, Integer>> getTagsByFrequency()
    {
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(tags.entrySet());
        sorted.sort((a, b) -> b.getValue() - a.getValue());
        return sorted;
    }

    public void saveTags(File file, String sourceName) throws IOException
    {
        try (PrintWriter out = new PrintWriter(file, StandardCharsets.UTF_8))
        {
            out.println("Tags extracted from: " + sourceName);
            out.println("Unique tags: " + tags.size());
            out.println();
            for (Map.Entry<String, Integer> entry : getTagsByFrequency())
            {
                out.printf("%-20s %d%n", entry.getKey(), entry.getValue());
            }
        }
    }
}
