import java.util.ArrayList;
import petriobj.*;

public class Task4 {

    public static void main(String[] args) throws Exception {
        final double timeMod = 100000.0;
        final double arrival = 1.0;
        final double serviceMain = 0.8;
        final double serviceAux = 1.5;
        final double pAux = 0.3;

        PetriP.initNext();
        PetriT.initNext();
        ArcIn.initNext();
        ArcOut.initNext();

        // prettier-ignore
        PetriP[] places = {
            new PetriP("source", 1),
            new PetriP("request", 0),
            new PetriP("queue_main", 0),
            new PetriP("free_main", 1),
            new PetriP("queue_aux", 0),
            new PetriP("free_aux", 1),
            new PetriP("done_main", 0),
            new PetriP("done_aux", 0)
        };

        // prettier-ignore
        PetriT[] transitions = {
            exp("arrival", arrival, 0),
            fork("to_main", 1 - pAux, 1),
            fork("to_aux", pAux, 1),
            exp("process_main", serviceMain, 0),
            exp("process_aux", serviceAux, 0)
        };

        // prettier-ignore
        ArcIn[] in = {
            new ArcIn(places[0], transitions[0], 1),
            new ArcIn(places[1], transitions[1], 1),
            new ArcIn(places[1], transitions[2], 1),
            new ArcIn(places[2], transitions[3], 1), new ArcIn(places[3], transitions[3], 1),
            new ArcIn(places[4], transitions[4], 1), new ArcIn(places[5], transitions[4], 1)
        };

        // prettier-ignore
        ArcOut[] out = {
            new ArcOut(transitions[0], places[0], 1), new ArcOut(transitions[0], places[1], 1),
            new ArcOut(transitions[1], places[2], 1),
            new ArcOut(transitions[2], places[4], 1),
            new ArcOut(transitions[3], places[3], 1), new ArcOut(transitions[3], places[6], 1),
            new ArcOut(transitions[4], places[5], 1), new ArcOut(transitions[4], places[7], 1)
        };

        ArrayList<PetriSim> list = new ArrayList<>();
        list.add(new PetriSim(new PetriNet("two_servers", places, transitions, in, out)));
        new PetriObjModel(list).go(timeMod);

        int doneMain = places[6].getMark();
        int doneAux = places[7].getMark();
        double loadMain = transitions[3].getMean();
        double loadAux = transitions[4].getMean();
        double queueMain = places[2].getMean();
        double queueAux = places[4].getMean();

        System.out.printf("time: %.0f min%n", timeMod);
        System.out.printf("processed main: %d%n", doneMain);
        System.out.printf("processed aux: %d%n", doneAux);
        System.out.printf("share of aux: %.4f%n", (double) doneAux / (doneMain + doneAux));

        System.out.println();
        System.out.printf("load main: %.4f%n", loadMain);
        System.out.printf("load aux: %.4f%n", loadAux);
        System.out.printf("mean queue main: %.4f%n", queueMain);
        System.out.printf("mean queue aux: %.4f%n", queueAux);
        System.out.printf("mean time in main (little's law): %.4f min%n", ((queueMain + loadMain) * timeMod) / doneMain);
        System.out.printf("mean time in aux (little's law): %.4f min%n", ((queueAux + loadAux) * timeMod) / doneAux);

        double rhoMain = ((1 - pAux) / arrival) * serviceMain;
        double rhoAux = (pAux / arrival) * serviceAux;

        System.out.println();
        System.out.println("analytic m/m/1:");
        System.out.printf("load main: %.4f%n", rhoMain);
        System.out.printf("load aux: %.4f%n", rhoAux);
        System.out.printf("mean queue main: %.4f%n", (rhoMain * rhoMain) / (1 - rhoMain));
        System.out.printf("mean queue aux: %.4f%n", (rhoAux * rhoAux) / (1 - rhoAux));
        System.out.printf("mean time in main: %.4f min%n", serviceMain / (1 - rhoMain));
        System.out.printf("mean time in aux: %.4f min%n", serviceAux / (1 - rhoAux));
    }

    static PetriT exp(String name, double mean, int priority) {
        PetriT t = new PetriT(name, mean, priority);
        t.setDistribution("exp", mean);
        return t;
    }

    static PetriT fork(String name, double probability, int priority) {
        PetriT t = new PetriT(name, 0.0, probability);
        t.setPriority(priority);
        return t;
    }
}
