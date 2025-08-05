package org.example;
import com.sun.tools.javac.Main;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeListener;
import java.util.concurrent.ExecutionException;
import java.beans.PropertyChangeEvent;

public class FindPrimes extends JFrame {
    private final JTextField highestPrimesTextField = new JTextField();
    private final JButton getPrimesButton = new JButton("Get Primes");
    private final JTextArea displayPrimesJTextArea = new JTextArea("Find Primes");
    private final JButton cancelButton = new JButton("Find Primes");
    private final JProgressBar progressJProgressBar = new JProgressBar();
    private final JLabel statusLabel = new JLabel();
    private primeCalculator calculator;
    public FindPrimes() {
        super("Finding primes with swing worker");
        setLayout(new BorderLayout());
        // initialize the panel to get a number from the user

        JPanel mainPanel = new JPanel();
        mainPanel.add(new JLabel("Find Primes less than:"));
        highestPrimesTextField.setColumns(5);
        mainPanel.add(highestPrimesTextField);
        getPrimesButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                progressJProgressBar.setValue(0); // reset the JProgress bar
                displayPrimesJTextArea.setText("");
                int number;
                try{
                    // get user input
                    number = Integer.parseInt(highestPrimesTextField.getText());
                }catch(NumberFormatException ex){
                    statusLabel.setText("Please enter an integar");
                    return;
                }
                calculator= new primeCalculator(number, displayPrimesJTextArea,statusLabel,getPrimesButton,cancelButton);
                // listen for progress bar property changes
                calculator.addPropertyChangeListener(new PropertyChangeListener() {
                    public void propertyChange(PropertyChangeEvent evt) {
                        // if the changed property is progress
                        // update the progress bar
                        if (evt.getPropertyName().equals("progress")) {
                            int newValue=(Integer)evt.getNewValue();
                            progressJProgressBar.setValue(newValue);
                        }
                    }
                });
                // disable get primes button and enable cancel button
                getPrimesButton.setEnabled(false);
                cancelButton.setEnabled(true);
                calculator.execute();
            }
        });
        mainPanel.add(getPrimesButton);
        // add a scrollable Jlist to display results of calculation
        displayPrimesJTextArea.setEditable(false);
        add(new JScrollPane(displayPrimesJTextArea, ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER));
        // initialize a panel to display cancelButton
        // progressJProgressBar and StatusJLabel

        JPanel bottomPanel = new JPanel(new GridLayout(1,3, 10,10 ));
        cancelButton.setEnabled(false);
        cancelButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                calculator.cancel(true);
            }
        });
        bottomPanel.add(cancelButton, BorderLayout.SOUTH);
        progressJProgressBar.setStringPainted(true);
        bottomPanel.add(progressJProgressBar);
        bottomPanel.add(statusLabel);

        add(mainPanel, BorderLayout.NORTH);
        add(bottomPanel, BorderLayout.SOUTH);
        setSize(350, 300);
        setVisible(true);
    }
    public static void main(String[] args) {
        FindPrimes frame = new FindPrimes();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    }
}