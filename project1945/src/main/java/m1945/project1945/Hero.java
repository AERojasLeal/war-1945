package m1945.project1945;
public class Hero extends Sprite {
    
    private int state;
    public void setState(int state) {
        this.state=state;
    }
    public int getState() {
        return state;
    }
    public Hero (int nFrames){
        super(nFrames);
    }

}    

