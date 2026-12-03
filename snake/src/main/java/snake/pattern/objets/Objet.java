package snake.pattern.objets;

import snake.pattern.utils.enumTypes.ItemType;
import snake.pattern.utils.features.FeaturesItem;

public class Objet 
{
    int x;
    int y;
    ItemType type;

    public Objet(FeaturesItem features)
    {
        x = features.getX();
        y = features.getY();
        type = features.getItemType();
    }

    public Objet(int x, int y, ItemType type) 
    {
        this.x = x;
        this.y = y;
        this.type = type;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public ItemType getType() {
        return type;
    }

    public void setType(ItemType type) {
        this.type = type;
    }

    

    
}
