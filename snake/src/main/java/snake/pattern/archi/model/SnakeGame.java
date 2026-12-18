package snake.pattern.archi.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import snake.pattern.agent.Agent;
import snake.pattern.agent.Fabrique;
import snake.pattern.agent.FabriqueSnake;
import snake.pattern.agent.strategie.RandomStrategie;
import snake.pattern.agent.strategie.SnakeStrategie;
import snake.pattern.agent.strategie.UserInputStrategy;
import snake.pattern.objets.Objet;
import snake.pattern.utils.enumTypes.AgentAction;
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


    AgentAction actionInterfaceGraphique;

    InputMap inputMap;

    List<Agent> agents;
    List<Objet> objets;

    float probaObjetAleatoire;

    SnakeStrategie[] strategies;
    
    public SnakeGame (int maxTurn, Long time, InputMap inputMap, float probaObjetAleatoire, SnakeStrategie... strategies)
    {
        super(maxTurn, time);
        this.inputMap = inputMap;
        this.probaObjetAleatoire = probaObjetAleatoire;
        this.strategies = strategies;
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
        int i = 0;
        for (FeaturesSnake snakeInfo : inputMap.getStart_snakes()) 
        {
            logger.debug("creation snake");
            //Utiliser les strategies passées en paramêtre
            SnakeStrategie strategie;
            if (strategies.length > 0) 
                strategie = strategies[i % strategies.length];
            else
                strategie = new UserInputStrategy();
            
            agents.add(fabrique.créerAgent(snakeInfo, strategie));
            i++;
        }

        logger.debug("agent snake : {} ", agents.toArray());
        notifierObservateurs();
    }


    /**    (non-Javadoc)
     * Notifier les vues d'un nouveau tour
     * @see snake.pattern.archi.model.Game#takeTurn()
     */
    @Override
    protected void takeTurn() 
    {
        
        logger.info("Tour {} du jeu en cours", curentTurn);
        
        for (Agent agent : agents) 
        {
            agent.updateState();
            agent.getStrategie().moveAgent(agent, actionInterfaceGraphique); // retourne une AgentAction (à utiliser dans )
        }
        gererMurs();
        inBound();
        gererObjets();
        gererCollisions();
        notifierObservateurs();
        gererFin();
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
                logger.debug("Snake malade pour 20 tours");
            }

            case INVINCIBILITY_BALL ->
            {
                agent.setInvincible(true);
                objets.remove(objet);
                logger.debug("Snake invincible pour 20 tours");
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

        // Un mur n'est jamais une case libre
        if (inputMap.get_walls()[x][y])
            return false;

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

    /**
     * Quand une pomme est mangée un objet peut apparaitre de façon aléatoire
     */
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
        logger.debug("{} généré en ({}, {})", type, pos.getX(), pos.getY());
    }

    private void gererMurs()
    {
        Iterator<Agent> it = agents.iterator();
        while (it.hasNext())
        {
            Agent agent = it.next();
            Position head = agent.getPosition().getFirst();

            if (estMur(head.getX(), head.getY()) && !agent.isInvincible())
            {
                logger.info("Snake détruit contre un mur en ({}, {})", head.getX(), head.getY());
                it.remove();
            }
        }
    }

    /**
     * Eviter les OutOfBound quand il n'y a pas de mur sur la carte
     * @param x
     * @param y
     * @return
     */
    private boolean estMur(int x, int y)
    {
        boolean[][] murs = inputMap.get_walls();

        if (murs == null || x < 0 || x >= murs.length || y < 0 || y >= murs[x].length)
            return false;

        return murs[x][y];
    }

    /**
     * Détruire les snake qui touchent un corps ou perde leur duel
     */
    private void gererCollisions()
    {
        List<Agent> detruits = new ArrayList<>();

        //Itérer sur les agents --> Une seule fonction ?
        for (Agent agent : agents)
        {
            if (agent.isInvincible())//Pas pris en compte
                continue;

            if (estDetruit(agent))
                detruits.add(agent);
        }

        // Retrait après coup : le résultat ne dépend pas de l'ordre dans la liste
        agents.removeAll(detruits);
    }

    /**
     * Vérifier si un agent doit être détruit
     * @param agent
     * @return vrai si l'agent doit être détruit
     */
    private boolean estDetruit(Agent agent)
    {
        Position head = agent.getPosition().getFirst();

        for (Agent autre : agents)
        {
            List<Position> corps = autre.getPosition();

            if (autre == agent)
            {
                // Son propre corps, sans la tête
                if (toucheSegments(head, corps))
                {
                    logger.info("Snake détruit : collision avec son propre corps");
                    return true;
                }
            }
            else if (memeCase(head, corps.getFirst()))
            {
                // Tête contre tête : le plus petit meurt, à égalité les deux meurent
                if (agent.getPosition().size() <= corps.size())
                {
                    logger.info("Snake détruit : tête contre tête ({} contre {})",
                            agent.getPosition().size(), corps.size());
                    return true;
                }
                // Sinon rien il a gagné
            }
            else if (toucheSegments(head, corps))
            {
                logger.info("Snake détruit : collision avec le corps d'un autre snake");
                return true;
            }
        }
        return false;
    }

    /**
     * 
     * @param head 
     * @param corps
     * @return
     */
    private boolean toucheSegments(Position head, List<Position> corps)
    {
        for (int i = 1; i < corps.size(); i++)
        {
            if (memeCase(head, corps.get(i)))
                return true;
        }
        return false;
    }

    /**
     * Petite fonction pour vérifier si des bouts d'agents sont sur la même case
     * @param a Une position
     * @param b Une autre position
     * @return vrai si les deux position sont les même
     */
    private boolean memeCase(Position a, Position b)
    {
        return a.getX() == b.getX() && a.getY() == b.getY();
    }

    private void gererFin()
    {
        if (agents.isEmpty()) 
            gameOver();
            
    }

    /**
     * Action depuis l'interface graphique
     * @param actionInterfaceGraphique une action utilisable par un agent
     */
    public void setActionInterfaceGraphique(AgentAction actionInterfaceGraphique)
    {
        this.actionInterfaceGraphique = actionInterfaceGraphique;
    }
}
