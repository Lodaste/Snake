package snake.pattern.agent;

import snake.pattern.agent.strategie.SnakeStrategie;
import snake.pattern.utils.features.FeaturesSnake;

/**
 * Fabrique Concrète pour les Snake
 * FabriqueSnake
 */
public class FabriqueSnake implements Fabrique
{

    @Override
    public Agent créerAgent(FeaturesSnake features, SnakeStrategie strategie) 
    {        
        return new Snake(strategie, features);
    }
    
}
