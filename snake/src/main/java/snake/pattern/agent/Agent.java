package snake.pattern.agent;

import java.util.ArrayList;

import snake.pattern.agent.strategie.SnakeStrategie;
import snake.pattern.utils.enumTypes.AgentAction;
import snake.pattern.utils.enumTypes.ColorSnake;
import snake.pattern.utils.features.Position;

/**
 * Classe représetant des agents du jeu (pour le moment des Snake)
 * Agent
 */
public abstract class Agent
{
    SnakeStrategie strategie;
    ArrayList<Position> positions;
    
    public Agent(SnakeStrategie strategie, ArrayList<Position> positions)
    {
        this.strategie = strategie;
        this.positions = new ArrayList<>(positions);
    }

    public abstract void updatePosition(AgentAction ation);
    public abstract AgentAction getLastAction();
    public abstract void setLastAction(AgentAction lastAction);

    public abstract boolean getCroissance();
    public abstract void setCroissance(boolean flag);

    public abstract ColorSnake getColorSnake();

    public abstract boolean isInvincible();
    public abstract void setInvincible(boolean isInvincible);
    
    public abstract boolean isSick();
    public abstract void setSick(boolean isSick);

    public abstract void updateState();

    

    public SnakeStrategie getStrategie() {
        return strategie;
    }

    public void setStrategie(SnakeStrategie strategie) {
        this.strategie = strategie;
    }

    public ArrayList<Position> getPosition() {
        return positions;
    }

    public void setPosition(ArrayList<Position> position) {
        this.positions = position;
    }

    
}
