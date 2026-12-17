package snake.pattern.agent;



import java.util.ArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import snake.pattern.agent.strategie.RandomStrategie;
import snake.pattern.agent.strategie.SnakeStrategie;
import snake.pattern.utils.enumTypes.AgentAction;
import snake.pattern.utils.enumTypes.ColorSnake;
import snake.pattern.utils.features.FeaturesSnake;
import snake.pattern.utils.features.Position;

/**
 * Agent principale du jeu
 * Snake
 */
public class Snake extends Agent
{
	/**
     * Logger de la classe
     */
    private static final Logger logger = LoggerFactory.getLogger(Snake.class);
	
	

    AgentAction lastAction;
	ColorSnake colorSnake;
	
	boolean isInvincible;
	boolean isSick;

	boolean croissance;

	int toursMalade;
	int toursInvincible;
    
  

	public Snake(SnakeStrategie strategie, ArrayList<Position> positions, AgentAction lastAction, ColorSnake colorSnake, boolean isInvincible, boolean isSick)
	{
		super(strategie, positions);
		croissance = false;
		this.lastAction  = lastAction;
		this.colorSnake = colorSnake;
		this.isInvincible = isInvincible;
		this.isSick = isSick;

		toursInvincible = 0;
		toursMalade = 0;
	}

	public Snake(SnakeStrategie strategie, FeaturesSnake features)
	{
		super(strategie, features.getPositions());
		croissance = false;
		this.lastAction  = features.getLastAction();
		this.colorSnake = features.getColorSnake();
		this.isInvincible = features.isInvincible();
		this.isSick = features.isSick();

		toursInvincible = 0;
		toursMalade = 0;
	}

	/**	(non-Javadoc)
	 * Met à jour la position d'un agent à partir de sa dernière action
	 * @see snake.pattern.agent.Agent#updatePosition(snake.pattern.utils.enumTypes.AgentAction)
	 */
	@Override
	public void updatePosition(AgentAction action)
	{
		//Mettre à jour la position
        int x = getPosition().getFirst().getX();
        int y = getPosition().getFirst().getY();
        logger.debug("x : {}, y : {}", x, y);
        switch (action) 
        {
            case AgentAction.MOVE_UP -> --y;
            case AgentAction.MOVE_DOWN -> ++y;
            case AgentAction.MOVE_RIGHT -> ++x;
            case AgentAction.MOVE_LEFT -> --x;

            default -> logger.error("Mouvement Impossible"); // Renvoyer une erreur

        }
		getPosition().addFirst(new Position(x, y));
        logger.debug("x : {}, y : {}", x, y);
	}

	public void updateState()
	{
		if (toursMalade > 0)
		{
			toursMalade--;
			
		}
		if (toursMalade == 0)
			isSick = false;

		if (toursInvincible > 0)
		{
			toursInvincible--;
			
		}
		if (toursInvincible == 0)
			isInvincible = false;
		logger.debug("{}, {}", toursInvincible, toursMalade );
	}

	public static Logger getLogger() {
		return logger;
	}

	public AgentAction getLastAction() {
		return lastAction;
	}

	public void setLastAction(AgentAction lastAction) {
		this.lastAction = lastAction;
	}

	public ColorSnake getColorSnake() {
		return colorSnake;
	}

	public void setColorSnake(ColorSnake colorSnake) {
		this.colorSnake = colorSnake;
	}

	public boolean isInvincible() {
		return isInvincible;
	}

	public void setInvincible(boolean isInvincible) {
		if(isInvincible) 
		{
			toursInvincible = 20;
			logger.debug("INVINCIBLE");
		}
			
		this.isInvincible = isInvincible;
	}

	public boolean isSick() {
		return isSick;
	}

	public void setSick(boolean isSick) {
		if(isSick) 
		{
			toursMalade = 20;
			logger.debug("MALADE");
		}
		this.isSick = isSick;
	}

	public boolean getCroissance() {
		return croissance;
	}

	public void setCroissance(boolean croissance) {
		this.croissance = croissance;
	}	
}
