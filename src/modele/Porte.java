package modele;

public class Porte extends Vide{
    private boolean ouverte;

    public Porte(Jeu _jeu) {
        super(_jeu);
        ouverte=false;
    }
    public void setOuverte(boolean b){
        ouverte=b;
    }
    public boolean getOuverte(){
        return ouverte;
    }
    @Override
    public boolean peutEtreParcouru() {
        return ouverte;
    }
}

