import java.awt.Graphics;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.ArrayList;
import javax.swing.JFrame;
import javax.swing.JPanel;
import m1945.project1945.Bullet;
import m1945.project1945.Enemy;
import m1945.project1945.Explode;
import m1945.project1945.Hero;
import m1945.project1945.Sprite;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;
import java.util.Random;
import javax.swing.ActionMap;
import javax.swing.InputMap;

public class War1945 extends JFrame {

    public War1945() {
        // Configuración de la ventana
        setTitle("WAR 1945 - HERO OF THE DAY");
        setSize(500, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Agregamos el panel personalizado
        add(new myGame());
    }

    // Clase interna que dibuja la imagen en un JPanel
    class myGame extends JPanel {
        private Sprite intro;
        private Hero hero;
        private Enemy[] enemies;
        private Bullet[] aBullet;
        private Explode[] explode;
        private Sprite[] tile;
        private int[][] map;
        
        // controles del jugador
        private boolean leftPressed = false, rightPressed = false, upPressed = false, downPressed = false;
        private int deltaX = 0, deltaY = 0;
        private final int PLAYER_SPEED = 5;

        // disparo
        private boolean fireOn = false;
        private int fireCooldown = 0;
        private final int FIRE_DELAY = 10; // número de ciclos entre disparos

        private int lives;
        private int cicle;
        private int shield;
        private int score;
        private int sleepTime;
        private int totalEnemy;
        private boolean playing;
        public boolean isPlaying() {
            return playing;
        }
        public void setPlaying(boolean playing) {
            this.playing = playing;
        }
        
        public myGame() {
        loadMap("/mapa.txt");
        setFocusable(true);
        setupKeyBindings();
        cicle=0;
        lives =3;
        playing=true;
        score =0;
        shield=20;
        sleepTime = 50;
        totalEnemy=6;

        // --- Intro ---
        intro = new Sprite(1);
        intro.addFrame(0, "/imagenes/intro.png");
        intro.on();

        // --- Hero ---
        hero = new Hero(1);
        hero.addFrame(0, "/imagenes/hero2.png");
        hero.setX(240);
        hero.setY(480);
        hero.on();

        // --- Enemigos ---
        enemies = new Enemy[20];
        for (int i = 1; i <= 6; i++) {
            enemies[i] = new Enemy(2);
            enemies[i].addFrame(0, "/imagenes/enemy1.png");
            enemies[i].addFrame(1, "/imagenes/enemy2.png");
            enemies[i].off();
        }

        // --- Balas ---
        aBullet = new Bullet[20];
        for (int i = 1; i <= 6; i++) {
            aBullet[i] = new Bullet(2);
            aBullet[i].addFrame(0, "/imagenes/mybullet.png");
            aBullet[i].addFrame(1, "/imagenes/enemybullet.png");
            aBullet[i].off();
        }

        // --- Explosiones ---
        explode = new Explode[7];
        for (int i = 1; i <= 6; i++) {
            explode[i] = new Explode(6);
            explode[i].addFrame(0, "/imagenes/explode1.png");
            explode[i].addFrame(1, "/imagenes/explode2.png");
            explode[i].addFrame(2, "/imagenes/explode3.png");
            explode[i].addFrame(3, "/imagenes/explode4.png");
            explode[i].addFrame(4, "/imagenes/explode5.png");
            explode[i].addFrame(5, "/imagenes/explode6.png");
            explode[i].off();
        }

        // --- Tiles ---
        tile = new Sprite[7];
        for (int i = 1; i <= 6; i++) {
            tile[i] = new Sprite(1);
            tile[i].addFrame(0, "/imagenes/tile" + i + ".png");
            tile[i].on();
        }
        // Iniciar loop de juego en un hilo
        new Thread(this::run).start();
        }
        
        // --- Método para cargar el mapa desde un recurso ---
        private void loadMap(String resourcePath) {
            try (InputStream in = getClass().getResourceAsStream(resourcePath)) {
                if (in == null) {
                    System.err.println("No se encontró el recurso: " + resourcePath);
                    map = new int[0][0];
                    return;
                }
                try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(in, StandardCharsets.UTF_8))) {

                    List<int[]> rows = new ArrayList<>();
                    String line;
                    while ((line = br.readLine()) != null) {
                        line = line.trim();
                        if (line.isEmpty() || line.startsWith("#")) continue;
                        String[] tokens = line.split("[,\\s]+");
                        int[] row = new int[tokens.length];
                        for (int i = 0; i < tokens.length; i++) {
                            row[i] = Integer.parseInt(tokens[i]);
                        }
                        rows.add(row);
                    }
                    map = rows.toArray(new int[rows.size()][]);
                }
            } catch (Exception e) {
                e.printStackTrace();
                map = new int[0][0];
            }
        }

    // --- Método para dibujar fondo ---
        private void drawMap(Graphics g) {
            int tileSize = 32;

            for (int row = 0; row < map.length; row++) {
                for (int col = 0; col < map[row].length; col++) {
                    int t = map[row][col];
                    if (t >= 1 && t < tile.length && tile[t] != null) {
                        tile[t].setX(col * tileSize);
                        tile[t].setY(row * tileSize);
                        tile[t].draw(g);
                    
                    }
                }
            }
        }    
        

        // --- Scroll ---
        private void doScroll() {
            for (int i = 1; i <= 6; i++) {
                if (tile[i].isActive()) {
                    tile[i].setY(tile[i].getY() + 2);
                    if (tile[i].getY() > getHeight()) {
                        tile[i].setY(-tile[i].getH());
                    }
                }
            }
        }
        
        //--- Velocidad ---
        private void updateVelocity() {
            deltaX = 0;
            deltaY = 0;
            if (leftPressed && !rightPressed)  deltaX = -PLAYER_SPEED;
            if (rightPressed && !leftPressed)  deltaX =  PLAYER_SPEED;
            if (upPressed && !downPressed)     deltaY = -PLAYER_SPEED;
            if (downPressed && !upPressed)     deltaY =  PLAYER_SPEED;
        }
        //---crear bala---
        private void spawnPlayerBullet() {
            int freeBullet = 0;
            for (int i = 1; i <= 6; i++) {
                if (!aBullet[i].isActive()) {
                    freeBullet = i;
                    break;
                }
            }
            if (freeBullet != 0) {
                // ajustar posición para que salga desde el centro superior de la nave
                int bx = hero.getX() + hero.getW() / 2;
                int by = hero.getY() - 5;
                    aBullet[freeBullet].setX(bx);
                    aBullet[freeBullet].setY(by);
                try {
                    aBullet[freeBullet].setOwner(1); // si tu Bullet tiene setOwner()
                } catch (Exception ignored) {}
                aBullet[freeBullet].on();
            }
        }
        

        // --- Player ---
        private void computePlayer() {
            if (!hero.isActive()) return;
                    // actualizar velocidad según teclas (booleanos)
            updateVelocity();

            // mover
            int nx = hero.getX() + deltaX;
            int ny = hero.getY() + deltaY;

            // límites (mantener dentro de la pantalla)
            if (nx < 0) nx = 0;
            if (nx > getWidth() - hero.getW()) nx = Math.max(0, getWidth() - hero.getW());
            if (ny < 0) ny = 0;
            if (ny > getHeight() - hero.getH()) ny = Math.max(0, getHeight() - hero.getH());

            hero.setX(nx);
            hero.setY(ny);

            // gestionar disparo con cooldown
            if (fireCooldown > 0) fireCooldown--;
            if (fireOn && fireCooldown == 0) {
                spawnPlayerBullet();
                fireCooldown = FIRE_DELAY;
            }
        }

        // --- Enemigos ---
        private void computeEnemies() {
            int freeEnemy,i;
            Random random = new java.util.Random();
            // Creamos un enemigo cada 20 ciclos
            if (cicle%50 == 0) {
                freeEnemy=0;
                // Buscar un enemigo libre
                for (i=1 ; i<=6 ; i++) {
                    if (!enemies[i].isActive()) {
                        freeEnemy=i;
                    }
                }
                // Asignar enemigo si hay una posición libre
                // en el array de enemigos
                if (freeEnemy != 0) {
                    enemies[freeEnemy].on();
                    enemies[freeEnemy].setX((Math.abs(random.nextInt()) % 500) + 1);
                    enemies[freeEnemy].setY(0);
                    enemies[freeEnemy].setState(1);
                    enemies[freeEnemy].setType((Math.abs(random.nextInt()) % 2) + 1);
                    enemies[freeEnemy].init(hero.getX());
                }
            }

            // Mover los enemigos
            for (i=1 ; i<=6 ; i++) {
                if (enemies[i].isActive()) {
                    enemies[i].doMovement();
                }
                // Mirar si la nave salió de la pantalla
                if ((enemies[i].getY() > getHeight()) || (enemies[i].getY() < 0)) {
                    enemies[i].off();
                }
            }
        }    

        // --- Balas ---
        private void computeBullets() {
           int freeBullet,theEnemy,i,j;
            // Crear disparo del jugador
            freeBullet=0;
            if (fireOn) {
            // Buscar un disparo libre
                for (i=1 ; i<=6 ; i++) {
                    if (!aBullet[i].isActive()) {
                        freeBullet=i;
                    }
                }
                if (freeBullet !=0) {
                    aBullet[freeBullet].on();
                    aBullet[freeBullet].setX(hero.getX());
                    aBullet[freeBullet].setY(hero.getY()-10);
                    aBullet[freeBullet].setOwner(1);
                }
            }
            // Crear disparo de enemigos
            freeBullet=0;
            theEnemy=0;
            for (i=1 ; i<=6 ; i++) {
                if (enemies[i].getType() == 1 && enemies[i].isActive() && enemies[i].getY() >
                    getHeight()/2 && enemies[i].getY() < (getHeight()/2)+5) {
                // Buscar un disparo libre
                    for (j=1 ; j<=6 ; j++) {
                        if (!aBullet[j].isActive()) {
                            freeBullet=j;
                            theEnemy=i;
                        }
                    }
                    if (freeBullet !=0) {
                        aBullet[freeBullet].on();
                        aBullet[freeBullet].setX(enemies[theEnemy].getX());
                        aBullet[freeBullet].setY(enemies[theEnemy].getY()+10);
                        aBullet[freeBullet].setOwner(2);
                    }
                }
            }
            // Mover los disparos
            for (i=1 ; i<=6 ; i++) {
                if (aBullet[i].isActive()) {
                    aBullet[i].doMovement();
                }
                // Mirar si el disparo salió de la pantalla
                if ((aBullet[i].getY() > getHeight()) || (aBullet[i].getY() <= 0)) {
                    aBullet[i].off();
                }
            }
        }        
 
        // --- Explosiones ---
        private void computeExplodes() {
            int i;
            for (i=1 ; i<=6 ; i++) {
                explode[i].doMovement();
            }
        }

        // --- Colisiones ---
        private void checkCollide() {
            int i,j;
            boolean collision;
            collision=false;
            // Colisión heroe-enemigo
            for (i=1 ; i<=6 ; i++) {
                if (hero.collide(enemies[i]) && enemies[i].isActive() && shield == 0) {
                    createExplode(hero.getX(),hero.getY());
                    createExplode(enemies[i].getX(),enemies[i].getY());
                    enemies[i].off();
                    collision=true;
                }
            }
            // Colisión heroe-disparo
            for (i=1 ; i<=6 ; i++) {
                if (aBullet[i].isActive() && hero.collide(aBullet[i]) && aBullet[i].getOwner() != 1 &&
                    shield == 0) {
                    createExplode(hero.getX(),hero.getY());
                    aBullet[i].off();
                    collision=true;
                }
            }
            // colisión enemigo-disparo
            for (i=1 ; i<=6 ; i++) {
                if (aBullet[i].getOwner() == 1 && aBullet[i].isActive()) {
                    for (j=1 ; j<=totalEnemy ; j++) {
                        if (enemies[j].isActive()) {
                            if (aBullet[i].collide(enemies[j])) {
                                createExplode(enemies[j].getX(),enemies[j].getY());
                                enemies[j].off();
                                aBullet[i].off();
                                score+=10;
                            }
                        }
                    }
                }
            }
            if (collision == true) {
                lives--;
                // poner heroe al estado inicial
                hero.setX(240);
                hero.setY(480);
                // Durante 20 ciclos nuestra nave será inmune
                shield=20;
                if (lives <= 0) {
                    playing=false;
                }
            }
            if (shield > 0)
                shield--;
        }

        private void createExplode(int posx, int posy) {
            int freeExplode,i;
            freeExplode=0;
            // Buscar una explosión libre
            for (i=1 ; i<=6 ; i++) {
                if (!explode[i].isActive()) {
                    freeExplode=i;
                }
            }
            if (freeExplode !=0) {
                explode[freeExplode].setState(1);
                explode[freeExplode].on();
                explode[freeExplode].setX(posx);
                explode[freeExplode].setY(posy);
            }
        }

        private int cycleCounter = 0;

        private void updateCounter() {
            cycleCounter++;
            if (cycleCounter > 9999) {
                cycleCounter = 0;
            }
        }

        // --- Bucle de juego ---
        private void run() {
            while (isPlaying()) {
        //        doScroll();
                computePlayer();
                computeEnemies();
                computeBullets();
                computeExplodes();
                checkCollide();
                updateCounter();
                repaint();

                try {
                    Thread.sleep(33);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }
        
        private void setupKeyBindings() {
            InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
            ActionMap am = getActionMap();

            // flechas
            im.put(KeyStroke.getKeyStroke("pressed LEFT"),  "leftPressed");
            im.put(KeyStroke.getKeyStroke("released LEFT"), "leftReleased");
            im.put(KeyStroke.getKeyStroke("pressed RIGHT"),  "rightPressed");
            im.put(KeyStroke.getKeyStroke("released RIGHT"), "rightReleased");
            im.put(KeyStroke.getKeyStroke("pressed UP"),  "upPressed");
            im.put(KeyStroke.getKeyStroke("released UP"), "upReleased");
            im.put(KeyStroke.getKeyStroke("pressed DOWN"),  "downPressed");
            im.put(KeyStroke.getKeyStroke("released DOWN"), "downReleased");

            // WASD
            im.put(KeyStroke.getKeyStroke("pressed A"),  "leftPressed");
            im.put(KeyStroke.getKeyStroke("released A"), "leftReleased");
            im.put(KeyStroke.getKeyStroke("pressed D"),  "rightPressed");
            im.put(KeyStroke.getKeyStroke("released D"), "rightReleased");
            im.put(KeyStroke.getKeyStroke("pressed W"),  "upPressed");
            im.put(KeyStroke.getKeyStroke("released W"), "upReleased");
            im.put(KeyStroke.getKeyStroke("pressed S"),  "downPressed");
            im.put(KeyStroke.getKeyStroke("released S"), "downReleased");

            // disparo (SPACE)
            im.put(KeyStroke.getKeyStroke("pressed SPACE"),  "firePressed");
            im.put(KeyStroke.getKeyStroke("released SPACE"), "fireReleased");

            am.put("leftPressed",  new AbstractAction(){ public void actionPerformed(ActionEvent e){ leftPressed = true; updateVelocity(); }});
            am.put("leftReleased", new AbstractAction(){ public void actionPerformed(ActionEvent e){ leftPressed = false; updateVelocity(); }});
            am.put("rightPressed",  new AbstractAction(){ public void actionPerformed(ActionEvent e){ rightPressed = true; updateVelocity(); }});
            am.put("rightReleased", new AbstractAction(){ public void actionPerformed(ActionEvent e){ rightPressed = false; updateVelocity(); }});
            am.put("upPressed",  new AbstractAction(){ public void actionPerformed(ActionEvent e){ upPressed = true; updateVelocity(); }});
            am.put("upReleased", new AbstractAction(){ public void actionPerformed(ActionEvent e){ upPressed = false; updateVelocity(); }});
            am.put("downPressed",  new AbstractAction(){ public void actionPerformed(ActionEvent e){ downPressed = true; updateVelocity(); }});
            am.put("downReleased", new AbstractAction(){ public void actionPerformed(ActionEvent e){ downPressed = false; updateVelocity(); }});

            am.put("firePressed",  new AbstractAction(){ public void actionPerformed(ActionEvent e){ fireOn = true; }});
            am.put("fireReleased", new AbstractAction(){ public void actionPerformed(ActionEvent e){ fireOn = false; }});
        }
        

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            if (playing == false) {
                intro.setX(1);
                intro.setY(1);
                intro.draw(g);
            } else {
                // Dibujar fondo
                drawMap(g);
                // Dibujar enemigos
                for (int i=1 ; i<=6 ; i++) {
                    if (enemies[i].isActive()) {
                        enemies[i].setX(enemies[i].getX());
                        enemies[i].setY(enemies[i].getY());
                        enemies[i].draw(g);
                    }
                }
                // Dibujar el jugador
                if (shield == 0 || shield%2 == 0) {
                    hero.setX(hero.getX());
                    hero.setY(hero.getY());
                    hero.draw(g);
                }
                // Dibujar disparos
                for (int i=1 ; i<=6 ; i++) {
                    if (aBullet[i].isActive()) {
                        aBullet[i].setX(aBullet[i].getX());
                        aBullet[i].setY(aBullet[i].getY());
                        aBullet[i].draw(g);
                    }
                }
                // Dibujar explosiones
                for (int i=1 ; i<=6 ; i++) {
                    if (explode[i].isActive()) explode[i].draw(g);
                }
            }
        }
    }
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            new War1945().setVisible(true);
          
        });
    }
}