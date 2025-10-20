package m1945.project1945;
import java.awt.Graphics;

public class Enemy extends Sprite {
   
    private int type,state,deltaX,deltaY;
 
    public void setState(int state) {
        this.state=state;
    }
    public int getState(int state) {
        return state;
    }
    public void setType(int type) {
        this.type=type;
    }
    public int getType() {
        return type;
    }
    public void doMovement() {
 // Los enemigos de tipo 2 cambiaran su trayectoria
 // al alcanzar una posición determinada (pos. 50)
        if (type == 2 && getY() > 50 && state != 2) {
 // paso al estado 2 (movimiento diagonal)
            state = 2;
            if (((Math.abs(Math.random()*10)) % 2) + 1 == 1) {
                deltaX=2;
            } else {
                deltaX=-2;
            }
        }
 // movemos la nave
        setX(getX()+deltaX);
        setY(getY()+deltaY);
 }
    public void init(int xhero) {
        deltaY=3;
        deltaX=0;
        if (type == 1) {
            if (xhero > getX()) {
                deltaX=2;
            } else {
                deltaX=-2;
            }
        }
    }
 // Sobrecarga del método draw de la clase Sprite
    @Override
    public void draw (Graphics g) {
        selFrame(type);
 // llamamos al método 'draw' de la clase padre (Sprite)
        super.draw(g);
    }
    public Enemy(int nFrames) {
        super(nFrames);
    }

}     

