package modele;

public class Portal extends Vide{

    Portal jumeau;
    Jeu jeu;
    boolean firstEntry=true;
    public Portal(Jeu _jeu){
        super(_jeu);
        jeu=_jeu;
    }
    @Override
    public boolean entrerSurLaCase(Entite e) {
        if(firstEntry){
            jumeau.firstEntry=false;
            //jeu.teleporterEntite(e,jumeau);
        }else{
            /*if(e.avancerDirectionChoisie(Direction.droite));
            else if(e.avancerDirectionChoisie(Direction.bas));
            else if(e.avancerDirectionChoisie(Direction.gauche));
            else e.avancerDirectionChoisie(Direction.haut);*/
        }
        return super.entrerSurLaCase(null);
    }

    public void setJumeau(Portal p){
        jumeau=p;
    }

}
