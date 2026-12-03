package snake.pattern.archi;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import snake.pattern.agent.Agent;
import snake.pattern.agent.Fabrique;
import snake.pattern.agent.FabriqueSnake;
import snake.pattern.agent.strategie.RandomStrategie;
import snake.pattern.archi.model.InputMap;
import snake.pattern.objets.Objet;
import snake.pattern.utils.enumTypes.ColorSnake;
import snake.pattern.utils.enumTypes.ItemType;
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
    private final Random random = new Random();


    InputMap inputMap;

    List<Agent> agents;
    List<Objet> objets;

    float probaObjetAleatoire;
    
    public SnakeGame (int maxTurn, Long time, InputMap inputMap, float probaObjetAleatoire)
    {
        super(maxTurn, time);
        this.inputMap = inputMap;
        this.probaObjetAleatoire = probaObjetAleatoire;
        agents = new ArrayList<>();
        objets = new ArrayList<>();

        logger.info("Probabilté objet : {}", probaObjetAleatoire);

        for (FeaturesItem item : inputMap.getStart_items()) {
            logger.info("{}", item.getItemType());
        }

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
        
        objets.clear();
        /**
         * Création des objets à partir de featureItem de InputMap
         */
        for (FeaturesItem item : inputMap.getStart_items()) 
        {
            logger.debug("creation {}", item.getItemType());
            objets.add(new Objet((item)));
        }
        /**
         * Création d'agent snake avec les informations présentes dans la liste de featureSnake de inputMap
         */
        agents.clear();
        Fabrique fabrique = new FabriqueSnake();
        for (FeaturesSnake snakeInfo : inputMap.getStart_snakes()) 
        {
            logger.debug("creation snake");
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
        gererObjets();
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
            snakes.add(new FeaturesSnake(agent.getPosition(), agent.getLastAction(), agent.getColorSnake(), agent.isInvincible() , agent.isSick()));   // à adapter au nom réel dans ta classe Agent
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
        logger.debug("getting objects");
        ArrayList<FeaturesItem> items = new ArrayList<>();
        for (Objet objet : objets) 
        {
            logger.debug("one object ...");
            items.add(new FeaturesItem(objet.getX(), objet.getY(), objet.getType()));   // à adapter au nom réel dans ta classe Agent
        }

        logger.debug("printing objects");
        for (FeaturesItem item : items)
        {
            logger.debug("{}", item.getItemType());
        }

        return items;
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

    /**
     * Gérer ce qui se passe si un snake "mange" un objet
     */
    private void gererObjets()
    {
        for (Agent agent : agents)
        {
            Position head = agent.getPosition().getFirst();

            // Attendre le tour suivant pour agrandir l'agent
            if (agent.getCroissance())
                agent.setCroissance(false);
            else
                agent.getPosition().removeLast();

            for (Objet objet : objets)
            {
                if (objet.getX() == head.getX() && objet.getY() == head.getY())
                {
                    logger.info("{} rencontré en ({}, {})", objet.getType(), head.getX(), head.getY());
                    
                    if(!agent.isSick()) //Il ne se passe rien si le snake est malade
                        appliquerEffet(objet, agent);

                    break;   // un seul objet par case
                }
            }
        }
    }

    /**
     * Applique l'effet d'un objet sur l'agent qui vient de le toucher
     */
    private void appliquerEffet(Objet objet, Agent agent)
    {
        switch (objet.getType())
        {
            case APPLE ->
            {
                agent.setCroissance(true);   // grandit au tour suivant
                deplacerObjet(objet);       // la pomme réapparaît ailleurs
                objetAlea();
            }
            case SICK_BALL ->
            {
                agent.setSick(true);
                objets.remove(objet);
                logger.info("Snake malade pour 20 tours");
            }

            case INVINCIBILITY_BALL ->
            {
                agent.setInvincible(true);
                objets.remove(objet);
                logger.info("Snake invincible pour 20 tours");
            }
            case BOX -> 
            {
                if (random.nextBoolean())
                    agent.setSick(true);
                else
                    agent.setInvincible(true);
                objets.remove(objet);
            }
            default -> logger.warn("Type d'objet non géré : {}", objet.getType());
        }
    }

    /**
     * Trouver une case sans objet si agent dessus
     */
    Position trouverCaseLibre()
    {
        List<Position> libres = new ArrayList<>();

        for (int x = 0; x < inputMap.getSizeX(); x++)
        {
            for (int y = 0; y < inputMap.getSizeY(); y++)
            {
                if (estLibre(x, y))
                    libres.add(new Position(x, y));
            }
        }

        if (libres.isEmpty())
            return null;

        return libres.get(random.nextInt(libres.size()));
    }

    /**
     * Méthode pour déplacer un objet (la pomme par exemple)
     * @param objet
     */
    private void deplacerObjet(Objet objet)
    {
        Position nouvelle = trouverCaseLibre();
        if (nouvelle == null)
        {
            logger.warn("Aucune case libre pour déplacer l'objet");
            return;
        }
        objet.setX(nouvelle.getX());
        objet.setY(nouvelle.getY());
        logger.debug("Objet déplacé en ({}, {})", nouvelle.getX(), nouvelle.getY());
    }

    /**
     * Une case est libre si aucun segment de snake ni aucun objet ne l'occupe
     */
    private boolean estLibre(int x, int y)
    {
        for (Agent agent : agents)
        {
            for (Position p : agent.getPosition())
            {
                if (p.getX() == x && p.getY() == y)
                    return false;
            }
        }

        for (Objet o : objets)
        {
            if (o.getX() == x && o.getY() == y)
                return false;
        }

        return true;
    }

    private void objetAlea()
    {
        if (random.nextDouble() >= probaObjetAleatoire)
            return;

        Position pos = trouverCaseLibre();
        if (pos == null)
            return;

        ItemType type;
        switch (random.nextInt(3))
        {
            case 0 -> type = ItemType.BOX;
            case 1 -> type = ItemType.SICK_BALL;
            default -> type = ItemType.INVINCIBILITY_BALL;
        }

        objets.add(new Objet(pos.getX(), pos.getY(), type));
        logger.info("{} généré en ({}, {})", type, pos.getX(), pos.getY());
    }
}
