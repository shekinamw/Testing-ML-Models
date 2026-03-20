package com.ontariotechu.sofe3980U;


import java.io.FileReader;
import java.util.List;
import com.opencsv.*;

/**
 * Evaluate Multiclass Classification
 *
 */
public class App
{
    public static void main( String[] args )
    {
        String filePath = "model.csv";
        FileReader filereader;
        List<String[]> allData;
        try {
            filereader = new FileReader(filePath);
            CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
            allData = csvReader.readAll();
        }
        catch(Exception e){
            System.out.println("Error reading the CSV file");
            return;
        }

        int numClasses = 5;
        float epsilon = 1e-15f;
        double sumCE = 0.0;
        int n = 0;

        // confusion[predicted][actual] — both 0-indexed
        int[][] confusion = new int[numClasses][numClasses];

        for (String[] row : allData) {
            // CSV columns: true, predicted_1, predicted_2, ..., predicted_5
            int y_true = Integer.parseInt(row[0]);  // class label 1..5
            float[] probs = new float[numClasses];
            for (int i = 0; i < numClasses; i++) {
                probs[i] = Float.parseFloat(row[i + 1]);
            }

            // Cross-entropy: use the probability for the true class
            int trueIndex = y_true - 1;  // convert 1-based to 0-based
            sumCE -= Math.log(probs[trueIndex] + epsilon);

            // Predicted class = argmax of probabilities
            int predIndex = 0;
            for (int i = 1; i < numClasses; i++) {
                if (probs[i] > probs[predIndex]) predIndex = i;
            }

            confusion[predIndex][trueIndex]++;
            n++;
        }

        float ce = (float)(sumCE / n);
        System.out.println("CE =" + ce);

        // Print confusion matrix
        System.out.println("Confusion matrix");
        System.out.print("\t\t");
        for (int j = 0; j < numClasses; j++) {
            System.out.print("y=" + (j+1) + "\t");
        }
        System.out.println();
        for (int i = 0; i < numClasses; i++) {
            System.out.print("\ty^=" + (i+1) + "\t");
            for (int j = 0; j < numClasses; j++) {
                System.out.print(confusion[i][j] + "\t");
            }
            System.out.println();
        }
    }
}
