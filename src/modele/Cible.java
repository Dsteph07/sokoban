package modele;

public class Cible extends Vide{
    private boolean ok=false;
    private Couleur coul;

    Jeu _j;
    public Cible(Jeu _jeu, Couleur c) {
        super(_jeu);
        _j=_jeu;
        coul=c;
    }
    public void setOk(boolean b){ok=b;}

    @Override
    public boolean entrerSurLaCase(Entite e) {
        if(e instanceof Bloc){
            Couleur CouleurBloc=((Bloc) e).getCouleur();
            if(CouleurBloc==coul){
                ok=true;
                System.out.println("la cible est satisfaite");
            }
        }

        return super.entrerSurLaCase(e);
    }

    @Override
    public void quitterLaCase() {

        if(this.e instanceof Bloc){

            Couleur CouleurBloc=((Bloc) this.e).getCouleur();
            if(CouleurBloc==coul){
                ok=false;
                System.out.println("la cible n'est plus satisfaite");
            }
        }
        super.quitterLaCase();
    }

    public Couleur getCouleur(){
        return coul;
    }

    public boolean estSatisfait(){
        return ok;
    }
}



