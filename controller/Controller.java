package controller;

import model.Simulator;
import view.*;

import javax.swing.*;

public class Controller {
    private Simulator simulator;
    MainFrame view;


    public Controller() {
        view = new MainFrame(this); //view
        simulator = new Simulator(this);  //model

    }

    /*
      The view triggers this method when one of the buttons on view are
      clicked.  Handle each event
     */
    public void buttonPressed(ButtonType button) {
        int index = 0;
        switch (button) {
            case Start:
                updateView("");  //clear contents
                updateView("Courses available for registration. . .");
                updateStatusList(new String[]{""}, true);
                simulator.startSimulation();
                //use the listboxes to log notifications
                break;

            case Stop:
                //not implemented
                String [] testStrings = {"Line 1", "Line 2", "Line 3"};
                updateStatusList(testStrings, true);
                break;
        }
    }


    //To clear the lest, stringInfo should be "".
    public void updateView(String stringInfo) {
        SwingUtilities.invokeLater(() -> view.updateEventLog(stringInfo));
    }

    //Update the status litbox with an array of strings.
    public void updateStatusList(String[] itemsToAdd, boolean clearList) {
        SwingUtilities.invokeLater(() -> view.updateStatusItemsList(itemsToAdd, clearList));
    }

    //Update the status litbox with a single line of text.
    public void updateStatusList(String text) {
        SwingUtilities.invokeLater(() -> view.updateStatusItemsList(text));
    }





}

