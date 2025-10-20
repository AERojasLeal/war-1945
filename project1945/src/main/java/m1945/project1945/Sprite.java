package m1945.project1945;

import java.awt.Graphics;
import javax.swing.ImageIcon;

public class Sprite {
    int posx, posy;
    boolean active;
    int frame;
    int nframes;
    ImageIcon[] sprites;

    // constructor. 'nframes' es el número de frames del Sprite.
    public Sprite(int nframes) {
        active = false;
        frame = 0;              // empieza en 0
        this.nframes = nframes;
        sprites = new ImageIcon[nframes];
    }

    public void setX(int x) { posx = x; }
    public void setY(int y) { posy = y; }
    public int getX() { return posx; }
    public int getY() { return posy; }

    public int getW() {
        return (sprites[frame] != null) ? sprites[frame].getIconWidth() : 0;
    }

    public int getH() {
        return (sprites[frame] != null) ? sprites[frame].getIconHeight() : 0;
    }

    public void on() { active = true; }
    public void off() { active = false; }
    public boolean isActive() { return active; }

    public void selFrame(int frameno) {
        if (frameno >= 0 && frameno < nframes) {
            frame = frameno;
        }
    }

    public int frames() { return nframes; }

    // Carga un archivo tipo .PNG y lo añade al sprite en el frame indicado
    public void addFrame(int frameno, String path) {
        if (frameno >= 0 && frameno < nframes) {
            sprites[frameno] = new ImageIcon(getClass().getResource(path));
            if (sprites[frameno] == null) {
                System.err.println("No se pudo cargar la imagen " + path);
            }
        } else {
            System.err.println("Frame fuera de rango: " + frameno);
        }
    }

    public boolean collide(Sprite sp) {
        int w1 = getW();
        int h1 = getH();
        int w2 = sp.getW();
        int h2 = sp.getH();
        int x1 = getX();
        int y1 = getY();
        int x2 = sp.getX();
        int y2 = sp.getY();

        return ((x1 + w1) > x2) && ((y1 + h1) > y2) && ((x2 + w2) > x1) && ((y2 + h2) > y1);
    }

    public void draw(Graphics g) {
        if (sprites[frame] != null) {
            g.drawImage(sprites[frame].getImage(), posx, posy, null);
        }
    }
}