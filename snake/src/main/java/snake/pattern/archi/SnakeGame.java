package snake.pattern.archi;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import snake.pattern.agent.Agent;
import snake.pattern.agent.Fabrique;
import snake.pattern.agent.FabriqueSnake;
import snake.pattern.agent.strategie.RandomStrategie;
import snake.pattern.archi.model.InputMap;
import snake.pattern.utils.enumTypes.ColorSnake;
import snake.pattern.utils.features.FeaturesItem;
import snake.pattern.utils.features.FeaturesSnake;
import snake.pattern.utils.features.Position;

/**
 * Logique de jeu pour le jeu de Snake
 * SnakeGame
 */
public class SnakeGame extends Game
{
     /**
     * Logger de classe
     */
    private static final Logger logger = LoggerFactory.getLogger(SnakeGame.class);

    InputMap inputMap;

    List<Agent> agents;
    List<FeaturesItem> items;
    
    public SnakeGame (int maxTurn, Long time, InputMap inputMap)
    {
        super(maxTurn, time);
        this.inputMap = inputMap;
        agents = new ArrayList<>();
        items = inputMap.getStart_items();

        for (FeaturesSnake snake : inputMap.getStart_snakes()) {
            logger.info("{}", snake);
        }

        logger.debug("Limites de la map : x = {}, y = {}", inputMap.getSizeX(), inputMap.getSizeY());
    }

    @Override
    protected boolean isGameOver()
    {
        return false;
    }


    @Override
    protected void initializeGame() 
    {
        logger.info("Début de la partie");
        
        /**
         * Création d'agent snake avec les informations présentes dans la liste de featureSnake de inputMap
         */
        agents.clear();
        Fabrique fabrique = new FabriqueSnake();
        for (FeaturesSnake snakeInfo : inputMap.getStart_snakes()) 
        {
            logger.debug("creation sanke one");
            agents.add(fabrique.créerAgent(snakeInfo, new RandomStrategie()));
        }

        logger.debug("agent snake : {} ", agents.toArray());
        notifierObservateurs();
    }


    /**    (non-Javadoc)
     * Notifier les vues d'un nouveau tour
     * @see snake.pattern.archi.Game#takeTurn()
     */
    @Override
    protected void takeTurn() 
    {
        
        logger.info("Tour {} du jeu en cours", curentTurn);
        for (Agent agent : agents) 
        {
            agent.getStrategie().moveAgent(agent); // retourne une AgentAction (à utiliser dans )
        }
        inBound();
        apples();
        notifierObservateurs();
    }


    @Override
    public void gameOver() 
    {
        isRunning = false;
        logger.info("Fin de la partie");
    }

    public InputMap getInputMap() {
        return inputMap;
    }

    /**
     * Transforme les caractéristiques des snakes vers des FeaturesSnake
     * @return FeaturesSnake utilisable par la vue
     */
    public ArrayList<FeaturesSnake> getSnakes() 
    {

        logger.debug("getting snakes");
        ArrayList<FeaturesSnake> snakes = new ArrayList<>();
        for (Agent agent : agents) 
        {
            logger.debug("one snake ...");
            snakes.add(new FeaturesSnake(agent.getPosition(), agent.getLastAction(), ColorSnake.Green, false , false));   // à adapter au nom réel dans ta classe Agent
        }

        logger.debug("printing snakes");
        for (FeaturesSnake snake : snakes)
        {
            logger.debug("{}", snake);
        }

        return snakes;
    }

    public ArrayList<FeaturesItem> getItems() 
    {
        return new ArrayList<>(items);
    }
    
    /**
     * Vérifie et ré-arrange la position des agents s'ils sont hors des limites de la carte
     */
    public void inBound()
    {
        int x = inputMap.getSizeX();
        int y = inputMap.getSizeY();
        Position head ;
        for (Agent agent : agents) 
        {
            head = agent.getPosition().getFirst();
            if(head.getX() >= x)
                head.setX(0);
            else if (head.getX() < 0)
                head.setX(x -1);
            else if (head.getY() >= y)
                head.setY(0);
            else if (head.getY() < 0)
                head.setY(y - 1);
        }
    }

    private void apples()
    {
        for (Agent agent : agents)
        {
            Position head = agent.getPosition().getFirst();
            boolean pommeMangee = false;


            //Attendre le tour suivant pour aggrandir l'agent
            if (agent.getCroissance())
            {
                agent.setCroissance(false);
            }
            else
            {
                agent.getPosition().removeLast();
            }

            Iterator<FeaturesItem> it = items.iterator();
            while (it.hasNext())
            {
                FeaturesItem item = it.next();
                if (item.getX() == head.getX() && item.getY() == head.getY())
                {
                    it.remove();        // la pomme disparaît
                    agent.setCroissance(true);
                    logger.info("Une pomme a été mangée en ({}, {})", head.getX(), head.getY());
                    break;              // une seule pomme par case
                }
            }
        }
    }
}
