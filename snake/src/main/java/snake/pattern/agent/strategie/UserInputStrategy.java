package snake.pattern.agent.strategie;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import snake.pattern.agent.Agent;
import snake.pattern.utils.enumTypes.AgentAction;

public class UserInputStrategy implements SnakeStrategie
{
    /**
     * Logger de la classe
     */
    private static final Logger logger = LoggerFactory.getLogger(UserInputStrategy.class);

    /**    (non-Javadoc)
     * Détermine simplement si un mouvement est légal ou non
     * @see snake.pattern.agent.strategie.SnakeStrategie#isLegalMove(snake.pattern.agent.Agent, snake.pattern.utils.enumTypes.AgentAction)
     */
    public boolean isLegalMove(Agent agent, AgentAction action)
    {
        return switch (agent.getLastAction())
        {
            case MOVE_UP -> action != AgentAction.MOVE_DOWN;
            case MOVE_DOWN -> action != AgentAction.MOVE_UP;
            case MOVE_LEFT -> action != AgentAction.MOVE_RIGHT;
            case MOVE_RIGHT -> action != AgentAction.MOVE_LEFT;
            default -> true;
        };
    }

    @Override
    public void moveAgent(Agent agent, AgentAction actionInterfaceGraphique) 
    {
        if (actionInterfaceGraphique == null || ! isLegalMove(agent, actionInterfaceGraphique)) 
        {
            AgentAction last = agent.getLastAction();
            logger.debug("moving : {} (last action)", last);

            agent.updatePosition(last);

            agent.setLastAction(last);
        }
        else
        {
            logger.debug("moving : {}", actionInterfaceGraphique);

            agent.updatePosition(actionInterfaceGraphique);

            agent.setLastAction(actionInterfaceGraphique);
        }
    }

}
