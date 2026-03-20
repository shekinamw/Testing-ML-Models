package com.ontariotechu.sofe3980U;


import java.io.FileReader;
import java.util.List;
import com.opencsv.*;

/**
 * Evaluate Single Variable Continuous Regression
 *
 */
public class App
{
    static void evaluateModel(String filePath) {
        FileReader filereader;
        List<String[]> allData;
        try {
            filereader = new FileReader(filePath);
            CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
            allData = csvReader.readAll();
        }
        catch(Exception e){
            System.out.println("Error reading the CSV file: " + filePath);
            return;
        }

        float epsilon = 1e-10f;
        double sumMSE = 0.0;
        double sumMAE = 0.0;
        double sumMARE = 0.0;
        int n = 0;

        for (String[] row : allData) {
            float y_true = Float.parseFloat(row[0]);
            float y_predicted = Float.parseFloat(row[1]);
            double diff = y_true - y_predicted;
            sumMSE += diff * diff;
            sumMAE += Math.abs(diff);
            sumMARE += Math.abs(diff) / (Math.abs(y_true) + epsilon);
            n++;
        }

        float mse  = (float)(sumMSE / n);
        float mae  = (float)(sumMAE / n);
        float mare = (float)(sumMARE / n);

        System.out.println("for " + filePath);
        System.out.println("\tMSE =" + mse);
        System.out.println("\tMAE =" + mae);
        System.out.println("\tMARE =" + mare);
    }

    public static void main( String[] args )
    {
        String[] models = {"model_1.csv", "model_2.csv", "model_3.csv"};
        float[] mseValues  = new float[3];
        float[] maeValues  = new float[3];
        float[] mareValues = new float[3];

        // Evaluate each model and collect metrics
        for (int m = 0; m < models.length; m++) {
            FileReader filereader;
            List<String[]> allData;
            try {
                filereader = new FileReader(models[m]);
                CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
                allData = csvReader.readAll();
            }
            catch(Exception e){
                System.out.println("Error reading the CSV file: " + models[m]);
                continue;
            }

            float epsilon = 1e-10f;
            double sumMSE = 0.0, sumMAE = 0.0, sumMARE = 0.0;
            int n = 0;

            for (String[] row : allData) {
                float y_true = Float.parseFloat(row[0]);
                float y_predicted = Float.parseFloat(row[1]);
                double diff = y_true - y_predicted;
                sumMSE  += diff * diff;
                sumMAE  += Math.abs(diff);
                sumMARE += Math.abs(diff) / (Math.abs(y_true) + epsilon);
                n++;
            }

            mseValues[m]  = (float)(sumMSE  / n);
            maeValues[m]  = (float)(sumMAE  / n);
            mareValues[m] = (float)(sumMARE / n);

            System.out.println("for " + models[m]);
            System.out.println("\tMSE ="  + mseValues[m]);
            System.out.println("\tMAE ="  + maeValues[m]);
            System.out.println("\tMARE =" + mareValues[m]);
        }

        // Find best model for each metric (lower is better)
        int bestMSE  = 0, bestMAE  = 0, bestMARE = 0;
        for (int i = 1; i < models.length; i++) {
            if (mseValues[i]  < mseValues[bestMSE])   bestMSE  = i;
            if (maeValues[i]  < maeValues[bestMAE])   bestMAE  = i;
            if (mareValues[i] < mareValues[bestMARE]) bestMARE = i;
        }

        System.out.println("According to MSE, The best model is "  + models[bestMSE]);
        System.out.println("According to MAE, The best model is "  + models[bestMAE]);
        System.out.println("According to MARE, The best model is " + models[bestMARE]);
    }
}
