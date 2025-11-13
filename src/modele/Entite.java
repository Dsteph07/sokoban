package modele;
import java.util.Stack;

/**
 * Entités amenées à bouger
 */
public abstract class Entite extends Obj {

    protected Case c;

    private Direction directionPrec= null;
    private Direction directionSuiv=null;
    public Entite(Jeu _jeu, Case _c) { super(_jeu); c = _c; c.setEntite(this);}

    public void quitterCase() {
        c = null;
    }

    public Case getCase() {
        return c;
    }

    public void setCase(Case _c) {
        c = _c;
    }

    public void allerSurCase(Case _c) {
        c = _c;
    }

    public boolean pousser(Direction d) {
        return false;
    }


    public boolean avancerDirectionChoisie(Direction d) {

        return jeu.deplacerEntite(this, d);
    }

    public void setDirectionPrec(Direction directionPrec) {
        this.directionPrec = directionPrec;
    }

    public Direction getDirectionPrec(){
        return directionPrec;
    }
    public void setDirectionSuiv(Direction directionSuiv){this.directionSuiv=directionSuiv;}
    public Direction getDirectionSuiv(){return directionSuiv;}
}
