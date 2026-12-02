package snake.pattern.agent;



import java.util.ArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import snake.pattern.agent.strategie.RandomStrategie;
import snake.pattern.agent.strategie.SnakeStrategie;
import snake.pattern.utils.enumTypes.AgentAction;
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
    private static final Logger logger = LoggerFactory.getLogger(RandomStrategie.class);
	
	AgentAction lastAction;

	Boolean croissance;

	public Snake(SnakeStrategie strategie,ArrayList<Position> position)
	{
		super(strategie, position);
		croissance = false;
		lastAction = AgentAction.MOVE_DOWN;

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

	public SnakeStrategie getStrategie() {
		return strategie;
	}

	public void setStrategie(SnakeStrategie strategie) {
		this.strategie = strategie;
	}

	public ArrayList<Position> getPosition() {
		return position;
	}

	public void setPosition(ArrayList<Position> position) {
		this.position = position;
	}

	public AgentAction getLastAction() {
		return lastAction;
	}

	public void setLastAction(AgentAction lasAction) {
		this.lastAction = lasAction;
	}

	public boolean getCroissance() {
		return croissance;
	}

	public void setCroissance(boolean croissance) {
		this.croissance = croissance;
	}

	
}
