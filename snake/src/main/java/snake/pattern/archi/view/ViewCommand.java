package snake.pattern.archi.view;

import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import snake.pattern.Test;
import snake.pattern.archi.controller.AbstractController;
import snake.pattern.archi.controller.ControllerSimpleGame;
import snake.pattern.archi.model.SimpleGame;
import snake.pattern.utils.Observable;
import snake.pattern.utils.Observateur;
import snake.pattern.utils.CommandStates.StartingState;
import snake.pattern.utils.CommandStates.ViewCommandState;
import snake.pattern.utils.enumTypes.AgentAction;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.lang.ModuleLayer.Controller;

/**
 * Classe permttant l'affichage de comandes pour contrôler une partie
 */
public class ViewCommand implements Observateur
{
    private static final Logger logger = LoggerFactory.getLogger(ViewCommand.class);
    /**
     * La fenêtre de cette interface
     */
    JFrame frame = new JFrame();

    /**
     * Nombre de tours courant
     */
    JLabel turns;

    JButton restartButton;

    JButton playButton;

    JButton pauseButton;

    JButton stepButton;

    ViewCommandState viewCommandState;

    JSlider turnsSlider;

    AbstractController controller;

    Observable game;

    public ViewCommand(AbstractController controller, Observable game) 
    {
        this.controller = controller;
        this.game = game;
        game.enregistrerObservateur(this);
        
        //Créer des propriétés pour la fenêtre
        frame.setSize(new Dimension(700, 250));
        frame.setResizable(false); 
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Dimension windowSize = frame.getSize();
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        Point centerPoint = ge.getCenterPoint();
        int dx = centerPoint.x - windowSize.width / 2 ;
        int dy = centerPoint.y - windowSize.height / 2 - 350;
        frame.setLocation(dx, dy);
        

        //Créer les trois conteneurs principaux de la fenêtre
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridLayout(2, 1));

        installerKeyBindings(mainPanel);

        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new GridLayout(1, 4));

        JPanel turnsPanel = new JPanel();
        turnsPanel.setLayout(new GridLayout(1, 2));

        //Intégrer les deux conteneurs dans le principal
        mainPanel.add(buttonsPanel);
        mainPanel.add(turnsPanel);

        //Créer des boutons et y mettre des icônes
        Icon restartIcon = new ImageIcon("snake/src/main/resources/icons/icon_restart.png");
        restartButton = new JButton(restartIcon);
        restartButton.setEnabled(false);

        Icon playIcon = new ImageIcon("snake/src/main/resources/icons/icon_play.png");
        playButton = new JButton(playIcon);

        Icon pauseIcon = new ImageIcon("snake/src/main/resources/icons/icon_pause.png"); 
        pauseButton = new JButton(pauseIcon);
        pauseButton.setEnabled(false);

        Icon stepIcon = new ImageIcon("snake/src/main/resources/icons/icon_step.png");
        stepButton = new JButton(stepIcon);

        turnsSlider = new JSlider(1, 10, 1);

        turnsSlider.setPaintTicks(true);
        turnsSlider.setPaintLabels(true);
        turnsSlider.setPaintTrack(true);
        turnsSlider.setMajorTickSpacing(1);

        // Retirer les liaisons flèches du slider 
        javax.swing.InputMap imSlider = turnsSlider.getInputMap(JComponent.WHEN_FOCUSED);
        imSlider.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0),    "none");
        imSlider.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0),  "none");
        imSlider.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0),  "none");
        imSlider.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "none");

        /**
         * Ajout d'actions pour les boutons
         */
        restartButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evenement) {
                controller.restart();
                viewCommandState.restart();
                logger.debug("Bouton restart utilisé");
            }
        });

        playButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evenement) {
                controller.play();
                viewCommandState.play();
                logger.debug("Bouton play utilisé");
            }
        });

        stepButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evenement) {
                controller.step();
                viewCommandState.step();
                logger.debug("Bouton step utilisé");
            }
        });

        pauseButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evenement) {
                controller.pause();
                viewCommandState.pause();
                logger.debug("Bouton pause utilisé");
            }
        });

        turnsSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) 
            {
                controller.setSpeed(1000 / turnsSlider.getValue() );
                logger.debug("Nombre de tours par scondes : {} ({})", turnsSlider.getValue(), 1000 / turnsSlider.getValue());
            }
        });
      

        //Ajouter les boutons au premier conteneur
        buttonsPanel.add(restartButton);
        buttonsPanel.add(playButton);
        buttonsPanel.add(stepButton);
        buttonsPanel.add(pauseButton);


        //Créer un sous conteneur pour une barre et un texte
        Panel subTurnsPanel = new Panel();
        subTurnsPanel.setLayout(new GridLayout(2, 1));

        JLabel turnsSec = new JLabel("Nobre de tours par secondes", JLabel.CENTER);
        

        //Ajouter les éléments au conteneur
        subTurnsPanel.add(turnsSec);
        subTurnsPanel.add(turnsSlider);

        //Créer un label pour le tour courant
        turns = new JLabel("Tour actuel : 0", JLabel.CENTER);

        //Ajouter les éléments au second conteneur
        turnsPanel.add(subTurnsPanel);
        turnsPanel.add(turns);

        //Ajouter le conteneur principal à la fenêtre
        frame.add(mainPanel);
        //Rendre la fenêtre visible
        frame.setVisible(true); 

        viewCommandState = new StartingState(this);
    }
    
    @Override
    public void actualiser(int curentTurn)
    {
        turns.setText("Tour actuel : " + curentTurn);
    }

     public JButton getRestartButton() {
        return restartButton;
    }

    public JButton getPlayButton() {
        return playButton;
    }

    public JButton getPauseButton() {
        return pauseButton;
    }

    public JButton getStepButton() {
        return stepButton;
    }


    public AbstractController getController() {
        return controller;
    }

    public void setViewCommandState(ViewCommandState viewCommandState) {
        this.viewCommandState = viewCommandState;
    }

    private void installerKeyBindings(JComponent composant)
    {
        // Attention : ici on utilise javax.swing.InputMap, pas ta classe InputMap du modèle
        javax.swing.InputMap im = composant.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        javax.swing.ActionMap am = composant.getActionMap();

        liaison(im, am, KeyEvent.VK_UP,    "haut",   AgentAction.MOVE_UP);
        liaison(im, am, KeyEvent.VK_DOWN,  "bas",    AgentAction.MOVE_DOWN);
        liaison(im, am, KeyEvent.VK_LEFT,  "gauche", AgentAction.MOVE_LEFT);
        liaison(im, am, KeyEvent.VK_RIGHT, "droite", AgentAction.MOVE_RIGHT);
    }

private void liaison(javax.swing.InputMap im, javax.swing.ActionMap am, int touche, String nom, AgentAction action)
{
    im.put(KeyStroke.getKeyStroke(touche, 0), nom);   // touche -> nom
    am.put(nom, new AbstractAction()                  // nom -> action
    {
        @Override
        public void actionPerformed(ActionEvent e)
        {
            controller.setActionInterfaceGraphique(action);
            logger.info("{}", action);
        }
    });
}
}
