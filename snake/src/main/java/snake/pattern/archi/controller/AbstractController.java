package snake.pattern.archi.controller;

import snake.pattern.archi.model.Game;
import snake.pattern.utils.enumTypes.AgentAction;

/**
 * Controlleur abstrait du modèle MVC
 * AbstractController
 */
public abstract class AbstractController 
{
    protected Game game;
    /**
     * arrêt et réinitialisation
     */
    public abstract void restart();

    /**
     * passage manuel d’une étape
     */
    public abstract void step();

    /**
     * passage automatique des étapes
     */
    public abstract void play();

    /**
     * interruption du passage automatique des étapes
     */
    public abstract void pause();

    /**
     * réglage de la vitesse du jeu
     */
    public abstract void setSpeed(double speed);

    public Game getGame() {
        return game;
    }

    /**
     * Transférer une action depuis l'interface graphique vers le jeu
     * @param actionInterfaceGraphique une action utilisable par un agent
     */
    public abstract void setActionInterfaceGraphique(AgentAction moveUp);

    
}
