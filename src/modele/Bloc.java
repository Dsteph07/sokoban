package modele;

public class Bloc extends Entite {

    private Couleur couleur ;
    public Bloc(Jeu _jeu, Case c, Couleur coul ) {
        super(_jeu, c);
        couleur= coul;
    }

    public boolean pousser(Direction d) {
        return jeu.deplacerEntite(this, d);
    }
    public Couleur getCouleur(){return couleur;};
}
