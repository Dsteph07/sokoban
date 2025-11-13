package modele;

public class Bouton extends Vide{
    private boolean appuye;

    public Bouton(Jeu _jeu) {
        super(_jeu);
        appuye=false;
    }
    public void setAppuye(boolean b){
        appuye=b;
    }
    public boolean getAppuye(){
        return appuye;
    }
    @Override
    public boolean entrerSurLaCase(Entite e) {
        appuye=true;
        return super.entrerSurLaCase(e);
    }
    @Override
    public void quitterLaCase() {
        appuye=false;
        super.quitterLaCase();
    }
}
