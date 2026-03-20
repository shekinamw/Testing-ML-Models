package com.ontariotechu.sofe3980U;


import java.io.FileReader;
import java.util.List;
import com.opencsv.*;

/**
 * Evaluate Single Variable Binary Regression
 *
 */
public class App
{
    public static void main( String[] args )
    {
        String[] models = {"model_1.csv", "model_2.csv", "model_3.csv"};

        float[] bceValues       = new float[3];
        float[] accuracyValues  = new float[3];
        float[] precisionValues = new float[3];
        float[] recallValues    = new float[3];
        float[] f1Values        = new float[3];
        float[] aucValues       = new float[3];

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

            int n = allData.size();
            int[] y_true      = new int[n];
            float[] y_pred    = new float[n];

            for (int i = 0; i < n; i++) {
                y_true[i] = Integer.parseInt(allData.get(i)[0]);
                y_pred[i] = Float.parseFloat(allData.get(i)[1]);
            }

            // --- BCE ---
            float epsilon = 1e-15f;
            double sumBCE = 0.0;
            for (int i = 0; i < n; i++) {
                if (y_true[i] == 1) {
                    sumBCE -= Math.log(y_pred[i] + epsilon);
                } else {
                    sumBCE -= Math.log(1.0 - y_pred[i] + epsilon);
                }
            }
            bceValues[m] = (float)(sumBCE / n);

            // --- Confusion matrix at threshold = 0.5 ---
            float threshold = 0.5f;
            int TP = 0, FP = 0, TN = 0, FN = 0;
            for (int i = 0; i < n; i++) {
                int y_binary = (y_pred[i] >= threshold) ? 1 : 0;
                if (y_true[i] == 1 && y_binary == 1) TP++;
                else if (y_true[i] == 0 && y_binary == 1) FP++;
                else if (y_true[i] == 0 && y_binary == 0) TN++;
                else FN++;
            }

            accuracyValues[m]  = (float)(TP + TN) / n;
            precisionValues[m] = (TP + FP > 0) ? (float)TP / (TP + FP) : 0f;
            recallValues[m]    = (TP + FN > 0) ? (float)TP / (TP + FN) : 0f;
            float prec = precisionValues[m], rec = recallValues[m];
            f1Values[m] = (prec + rec > 0) ? 2f * prec * rec / (prec + rec) : 0f;

            // --- AUC-ROC ---
            int n_positive = 0, n_negative = 0;
            for (int i = 0; i < n; i++) {
                if (y_true[i] == 1) n_positive++;
                else n_negative++;
            }

            float[] xROC = new float[101];
            float[] yROC = new float[101];
            for (int t = 0; t <= 100; t++) {
                float th = t / 100.0f;
                int tp_roc = 0, fp_roc = 0;
                for (int i = 0; i < n; i++) {
                    if (y_true[i] == 1 && y_pred[i] >= th) tp_roc++;
                    if (y_true[i] == 0 && y_pred[i] >= th) fp_roc++;
                }
                yROC[t] = (n_positive > 0) ? (float)tp_roc / n_positive : 0f;
                xROC[t] = (n_negative > 0) ? (float)fp_roc / n_negative : 0f;
            }

            double auc = 0.0;
            for (int i = 1; i <= 100; i++) {
                auc += (yROC[i-1] + yROC[i]) * Math.abs(xROC[i-1] - xROC[i]) / 2.0;
            }
            aucValues[m] = (float)auc;

            // --- Print results ---
            System.out.println("for " + models[m]);
            System.out.println("\tBCE =" + bceValues[m]);
            System.out.println("\tConfusion matrix");
            System.out.println("\t\t\ty=1      y=0");
            System.out.println("\t\ty^=1\t" + TP + "\t" + FP);
            System.out.println("\t\ty^=0\t" + FN + "\t" + TN);
            System.out.println("\tAccuracy ="  + accuracyValues[m]);
            System.out.println("\tPrecision =" + precisionValues[m]);
            System.out.println("\tRecall ="    + recallValues[m]);
            System.out.println("\tf1 score ="  + f1Values[m]);
            System.out.println("\tauc roc ="   + aucValues[m]);
        }

        // Find best model (BCE: lower is better; others: higher is better)
        int bestBCE       = 0, bestAcc  = 0, bestPrec = 0;
        int bestRec       = 0, bestF1   = 0, bestAUC  = 0;
        for (int i = 1; i < models.length; i++) {
            if (bceValues[i]       < bceValues[bestBCE])           bestBCE  = i;
            if (accuracyValues[i]  > accuracyValues[bestAcc])      bestAcc  = i;
            if (precisionValues[i] > precisionValues[bestPrec])    bestPrec = i;
            if (recallValues[i]    > recallValues[bestRec])        bestRec  = i;
            if (f1Values[i]        > f1Values[bestF1])             bestF1   = i;
            if (aucValues[i]       > aucValues[bestAUC])           bestAUC  = i;
        }

        System.out.println("According to BCE, The best model is "       + models[bestBCE]);
        System.out.println("According to Accuracy, The best model is "  + models[bestAcc]);
        System.out.println("According to Precision, The best model is " + models[bestPrec]);
        System.out.println("According to Recall, The best model is "    + models[bestRec]);
        System.out.println("According to F1 score, The best model is "  + models[bestF1]);
        System.out.println("According to AUC ROC, The best model is "   + models[bestAUC]);
    }
}
