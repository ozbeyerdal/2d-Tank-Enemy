import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;

public class ScoreManager {
    private static final String FILE_NAME = "data/scores.csv";

    public static synchronized void saveScore(String name, int score) {
        try {
            File dataFolder = new File("data");
            if (!dataFolder.exists()) {
                dataFolder.mkdir();
            }
            File file = new File(FILE_NAME);
            boolean needsHeader = !file.exists() || file.length() == 0;

            PrintWriter writer = new PrintWriter(new FileWriter(file,true));

            if (needsHeader) {
                writer.println("name,date,time,score");
            }

            Date now = new Date();
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");

            String safeName = name.replace(',',' ');
            writer.println(safeName + ","+ dateFormat.format(now) +"," + timeFormat.format(now) + "," + score);
            writer.close();
        }
        catch (Exception e) {
            System.out.println("Score could not be saved: "+e.getMessage());
        }
    }

    public static synchronized ArrayList<ScoreRecord> loadScores() {
        ArrayList<ScoreRecord> scores = new ArrayList<ScoreRecord>();
        try {
            File file = new File(FILE_NAME);
            if (!file.exists()) {
                return scores;
            }
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line = reader.readLine();

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 4) {
                    String name = parts[0];
                    String date = parts[1];
                    String time = parts[2];
                    int score = Integer.parseInt(parts[3]);
                    scores.add(new ScoreRecord(name,date,time, score));
                }
            }
            reader.close();
            Collections.sort(scores);
        }
        catch (Exception e) {
            System.out.println("Scores could not be loaded:" +e.getMessage());
        }
        return scores;
    }

    public static synchronized String getTopTenText() {
        ArrayList<ScoreRecord>scores = loadScores();
        if (scores.size()== 0) {
            return "There is no score yet";
        }
        String text ="Top 10 high scores\n";
        
        int limit = scores.size();
        if (limit > 10) {
            limit = 10;
        }
        for (int i = 0; i < limit; i++) {
            ScoreRecord record = scores.get(i);
            text += (i + 1) + "."+record.toString()+ "\n";
        }
        return text;
    }
}
