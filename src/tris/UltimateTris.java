// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import griglia.Griglia;   // vi servirà

/**
 * Una partita di Ultimate Tris: nove tris piccoli dentro un tris grande, 3 × 3.
 * Una casella si indica con quattro numeri da 0 a 2: rigaGrande e colonnaGrande dicono il tris
 * piccolo, riga e colonna la casella dentro il tris piccolo (dall'alto e da sinistra).
 *
 * Le regole:
 * 1. Comincia X; poi si gioca a turno. Si gioca in una casella vuota.
 * 2. La casella in cui si gioca manda l'altro nel tris piccolo nella stessa posizione: chi gioca
 *    nella casella (riga, colonna) di un tris piccolo manda l'avversario nel tris piccolo
 *    (riga, colonna) del tris grande. Alla prima mossa si gioca dove si vuole.
 * 3. Un tris piccolo lo vince chi ci fa tris per primo; da quel momento lì non si gioca più.
 *    Un tris piccolo pieno senza tris non lo vince nessuno.
 * 4. Se il tris piccolo dove si è mandati è già vinto o pieno, si gioca in qualunque tris piccolo
 *    non vinto e non pieno.
 * 5. Vince la partita chi vince tre tris piccoli in fila (riga, colonna o diagonale del tris grande):
 *    lì la partita finisce, e non si gioca più.
 *    Se non resta nessuna mossa possibile e nessuno ha vinto, la partita finisce pari.
 */
public class UltimateTris {
    // scrivete qui i campi che vi servono: le caselle in una Griglia (un tris piccolo è una
    // Griglia<Segno>, il tris grande una Griglia<Griglia<Segno>>), di chi è il turno, dove si è mandati
    private final Griglia<Griglia<Segno>> grande;
    private final Segno[][] vincitoriPiccoli;
    private Segno turno;
    private int rigaVincolo;  // -1 significa che si puo scegliere qualun que tris piccolo valido
    private int colonnaVincolo; // -1 significa che si puo scegliere qualun que tris piccolo valido

    /** Una partita nuova: tutte le caselle vuote, tocca a X, si gioca dove si vuole. */
    public UltimateTris() {
        this.grande = new Griglia<>(3, 3);
        this.vincitoriPiccoli = new Segno[3][3];
        for (int r = 0; r < 3; r++){
            for (int c = 0; c < 3; c++){
                this.grande.metti(r, c, new Griglia<>(3, 3));
            }
        }
        this.turno = Segno.X;
        this.rigaVincolo = -1;
        this.colonnaVincolo = -1;
    }

    /** Chi deve giocare adesso: X o O. */
    public Segno getTurno() {
        return turno;
    }

    /** Il segno nella casella, o null se è vuota. Se uno dei numeri non è fra 0 e 2 lancia IllegalArgumentException. */
    public Segno get(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        controllaIndici(rigaGrande, colonnaGrande, riga, colonna);
        return grande.get(rigaGrande, colonnaGrande).get(riga, colonna);
    }

    /** Chi ha vinto il tris piccolo (rigaGrande, colonnaGrande), o null se non l'ha vinto nessuno. Se fuori, IllegalArgumentException. */
    public Segno getVincitore(int rigaGrande, int colonnaGrande) {
        controllaIndiceSingolo(rigaGrande);
        controllaIndiceSingolo(colonnaGrande);
        return vincitoriPiccoli[rigaGrande][colonnaGrande];
    }

    /** Chi ha vinto la partita, o null se non l'ha vinta nessuno (ancora, o perché è finita pari). */
    public Segno getVincitore() {
        for (int i = 0; i<3; i++){
            Segno riga = lineaUguale(
                vincitoriPiccoli[i][0],
                vincitoriPiccoli[i][1],
                vincitoriPiccoli[i][2]
            );
            if (riga != null){
                return riga;
            }

            Segno colonna = lineaUguale(
                vincitoriPiccoli[0][i],
                vincitoriPiccoli[1][i],
                vincitoriPiccoli[2][i]
            );
            if (colonna != null) {
                return colonna;
            }
        }
        Segno diag1 = lineaUguale(
            vincitoriPiccoli[0][0],
            vincitoriPiccoli[1][1],
            vincitoriPiccoli[2][2]
        );

        if (diag1 != null){
            return diag1;
        }

        return lineaUguale(
            vincitoriPiccoli[0][2],
            vincitoriPiccoli[1][1],
            vincitoriPiccoli[2][0]
        );
    }

    /** Vero se la partita è finita: qualcuno l'ha vinta, o non resta nessuna mossa possibile. */
    public boolean isFinita() {
        if (getVincitore() != null){
            return true;
        }
        return !esisteMossaValida();
    }

    /**
     * Vero se chi ha il turno può giocare in quella casella, secondo le regole: i numeri fra 0 e 2,
     * la partita non finita, la casella vuota, il tris piccolo non vinto, e quello dove si è mandati
     * (o uno qualunque non vinto e non pieno, se quello dove si è mandati è vinto o pieno).
     */
    public boolean isValida(int rigaGrande, int colonnaGrande, int riga, int colonna) {
       if (!inRange(rigaGrande) || !inRange(colonnaGrande) || !inRange(riga) || !inRange(colonna)){
        return false;
       }
       if (isFinita()){
        return false;
       }
       if(!trisPiccoloGiocabile(rigaGrande, colonnaGrande)){
        return false;
       }
       if (rigaVincolo != -1 && colonnaVincolo != -1){
        if(rigaGrande != rigaVincolo || colonnaGrande != colonnaVincolo){
            return false;
        }
       }
       Griglia<Segno> piccola = grande.get(rigaGrande, colonnaGrande);
       return piccola.isVuota(riga, colonna);
    }

    /**
     * Mette il segno di chi ha il turno nella casella, e passa il turno all'altro.
     * Se la mossa non è valida (isValida è falso) lancia IllegalArgumentException, e la partita non cambia.
     */
    public void gioca(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (!isValida(rigaGrande, colonnaGrande, riga, colonna)){
            throw new IllegalArgumentException("Mossa non valida");
        }

        Griglia<Segno> piccola = grande.get(rigaGrande, colonnaGrande);
        piccola.metti(riga, colonna, turno);

        if (vincitoriPiccoli[rigaGrande][colonnaGrande] == null) {
            Segno vincitorePiccolo = piccola.tris();
            if (vincitorePiccolo != null){
                vincitoriPiccoli[rigaGrande][colonnaGrande] = vincitorePiccolo;
            }
        }

        if (trisPiccoloGiocabile(riga, colonna)){
            rigaVincolo = riga;
            colonnaVincolo = colonna;
        } else {
            rigaVincolo = -1;
            colonnaVincolo = -1;
        }
        turno = (turno == Segno.X) ? Segno.O : Segno.X;
    }

    private boolean trisPiccoloGiocabile(int rg, int cg) {
        if (vincitoriPiccoli[rg][cg] != null){
            return false;
        }
        Griglia<Segno> piccola = grande.get(rg, cg);
        return !piccola.isPiena();
    }

    private boolean esisteMossaValida() {
        for (int rg = 0; rg < 3; rg++){
            for(int cg = 0; cg < 3; cg ++){
                if (!trisPiccoloGiocabile(rg, cg)){
                    continue;
                }
                for (int r = 0; r<3; r++){
                        for (int c = 0; c < 3; c++){
                            if (grande.get(rg, cg).isVuota(r, c)) {
                                return true;
                            }
                        }
                    }
            }
        }

        return false;
    }

    private static Segno lineaUguale(Segno a, Segno b, Segno c) {
        if (a != null && a == b && b == c){
            return a;
        }
        return null;
    }

    private  static boolean inRange(int v){
        return v >= 0 && v <= 2;
    }

    private static void controllaIndiceSingolo(int v) {
        if (!inRange(v)) {
            throw new IllegalArgumentException("Indice fuori intervallo 0..2: " + v);
        }
    }

    private static void controllaIndici(int rg, int cg, int r, int c){
        controllaIndiceSingolo(rg);
        controllaIndiceSingolo(cg);
        controllaIndiceSingolo(r);
        controllaIndiceSingolo(c);
    }
}