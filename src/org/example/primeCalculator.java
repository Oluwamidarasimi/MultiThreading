package org.example;
import javax.swing.JTextArea;
import javax.swing.JLabel;
import javax.swing.JButton;
import javax.swing.SwingWorker;
import javax.swing.*;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

public class primeCalculator extends SwingWorker<Integer, Integer> {
    private final Random generator = new Random();
    private final JTextArea intermediateJTextArea;
    private final JButton getPrimeJButton;
    private final JButton cancelJButton;
    private final JLabel statusJLabel;
    private final boolean [] primes;

    public primeCalculator(int max, JTextArea intermediate, JLabel Status, JButton getPrimes, JButton cancel) {
        intermediateJTextArea = intermediate;
        statusJLabel = Status;
        getPrimeJButton = getPrimes;
        cancelJButton = cancel;
        primes = new boolean[max];
        // initialize all prime array values to true
        Arrays.fill(primes, true);
    }
    public Integer doInBackground() {
        int count = 0;
        // starting at the third value, cycle through the array and put
        // false as the value of any greater number that is a multiple
        for (int i = 2; i < primes.length; i++) {
            if (isCancelled()) {
                return count;
            }else{
                setProgress(100*(i+1)/primes.length);
            }
            try{
                Thread.sleep(generator.nextInt(5));
            }catch(InterruptedException e){
                statusJLabel.setText("Worker thread interrupted");
            }
            if (primes[i]) {
                publish(i);
                ++count;
                for (int j = i+i; j < primes.length;j+=i) {
                    primes[j] = false;
                }
            }
        }
        return count;
    }

    // display all the published value in prime list
    protected void process(List<Integer> publishedVals) {
        for (int i = 0; i < publishedVals.size(); i++) {
            intermediateJTextArea.append(publishedVals.get(i) + "\n");
        }
    }
    protected void done() {
        getPrimeJButton.setEnabled(true);
        cancelJButton.setEnabled(false);
        int numPrimes=0;
        try {
            numPrimes = get();
        } catch (InterruptedException e) {
            statusJLabel.setText("interrupted while waiting for results");
            return;
        } catch (ExecutionException ex) {
            statusJLabel.setText("execution exception");
        }

        catch (CancellationException e) {
            statusJLabel.setText("cancelled");
            return;
        }
        statusJLabel.setText("Found" + numPrimes + "primes");
    }
}