package m1945.project1945;
import java.awt.Graphics;

public class Explode extends Sprite {
    
    private int state;

    public Explode(int nFrames) {
        super(nFrames);
        state=1;
    }
    public void setState(int state) {
        this.state=state;
    }
    public int getState() {
        return state;
    }
    public void doMovement() {
        state++;
        if (state > super.frames())
            super.off();
    }
 // Sobrecarga del método draw de la clase Sprite
    @Override
    public void draw (Graphics g) {
        selFrame(state);
 // llamamos al método 'draw' de la clase padre (Sprite)
        super.draw(g);
 }

}     

