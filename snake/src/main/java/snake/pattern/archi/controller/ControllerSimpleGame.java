package snake.pattern.archi.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import snake.pattern.archi.model.Game;
import snake.pattern.archi.model.SimpleGame;
import snake.pattern.archi.view.ViewCommand;
import snake.pattern.archi.view.ViewSimpleGame;
import snake.pattern.utils.enumTypes.AgentAction;

/**
 * Classe concrète de controlleur pour les tests initiaux
 * ControllerSimpleGame
 */
public class ControllerSimpleGame extends AbstractController 
{
    /**
     * Controlleur de la classe
     */
    private static final Logger logger = LoggerFactory.getLogger(ControllerSimpleGame.class);

    public ControllerSimpleGame(Game game)
    {
       this.game = game;    //Hériter de game par Abstract controlleur

       ViewCommand viewCommand = new ViewCommand(this, game);
       ViewSimpleGame viewSimpleGame = new ViewSimpleGame(this, game);
    }

    @Override
    public void restart()
    {
        game.gameOver();
        game.init();
        logger.debug("Restart");
    }

    @Override 
    public void step()
    {
        game.step();
        logger.debug("Step");
    }

    @Override 
    public void play()
    {
        game.launch();
        logger.debug("Play");
    }

    @Override 
    public void pause()
    {
        game.pause();
        logger.debug("Pause");
    }

    @Override 
    public void setSpeed(double speed)
    {
        game.setTime((long) speed * 1000);
    }

    @Override
    public void setActionInterfaceGraphique(AgentAction moveUp) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'setActionInterfaceGraphique'");
    }
}
