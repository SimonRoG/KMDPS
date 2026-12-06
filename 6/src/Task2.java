import java.util.ArrayList;
import petriobj.*;

public class Task2 {

    public static void main(String[] args) throws Exception {
        final double timeMod = 1000.0;

        PetriP.initNext();
        PetriT.initNext();
        ArcIn.initNext();
        ArcOut.initNext();

        // prettier-ignore
        PetriP[] places = {
            new PetriP("generator", 1),
            new PetriP("queue1", 0),
            new PetriP("free1", 1),
            new PetriP("queue2", 0),
            new PetriP("free2", 1),
            new PetriP("queue3", 0),
            new PetriP("free3", 1),
            new PetriP("queue4", 0),
            new PetriP("free4", 1),
            new PetriP("queue5", 0),
            new PetriP("free5", 1),
            new PetriP("processed", 0)
        };

        // prettier-ignore
        PetriT[] transitions = {
            det("generation", 0.25, 1),
            exp("process1", 1.0, 2),
            det("move1-2", 1.0, 1),
            exp("process2", 1.0, 2),
            det("move2-3", 1.0, 1),
            exp("process3", 1.0, 2),
            det("move3-4", 1.0, 1),
            exp("process4", 1.0, 2),
            det("move4-5", 1.0, 1),
            exp("process5", 1.0, 2),
            det("return", 5.0, 1)
        };

        // prettier-ignore
        ArcIn[] in = {
            new ArcIn(places[0], transitions[0], 1),
            new ArcIn(places[1], transitions[1], 1),
            new ArcIn(places[2], transitions[1], 1),
            new ArcIn(places[1], transitions[2], 1),
            new ArcIn(places[3], transitions[3], 1),
            new ArcIn(places[4], transitions[3], 1),
            new ArcIn(places[3], transitions[4], 1),
            new ArcIn(places[5], transitions[5], 1),
            new ArcIn(places[6], transitions[5], 1),
            new ArcIn(places[5], transitions[6], 1),
            new ArcIn(places[7], transitions[7], 1),
            new ArcIn(places[8], transitions[7], 1),
            new ArcIn(places[7], transitions[8], 1),
            new ArcIn(places[9], transitions[9], 1),
            new ArcIn(places[10], transitions[9], 1),
            new ArcIn(places[9], transitions[10], 1)
        };

        // prettier-ignore
        ArcOut[] out = {
            new ArcOut(transitions[0], places[0], 1),
            new ArcOut(transitions[0], places[1], 1),
            new ArcOut(transitions[1], places[2], 1),
            new ArcOut(transitions[1], places[11], 1),
            new ArcOut(transitions[2], places[3], 1),
            new ArcOut(transitions[3], places[4], 1),
            new ArcOut(transitions[3], places[11], 1),
            new ArcOut(transitions[4], places[5], 1),
            new ArcOut(transitions[5], places[6], 1),
            new ArcOut(transitions[5], places[11], 1),
            new ArcOut(transitions[6], places[7], 1),
            new ArcOut(transitions[7], places[8], 1),
            new ArcOut(transitions[7], places[11], 1),
            new ArcOut(transitions[8], places[9], 1),
            new ArcOut(transitions[9], places[10], 1),
            new ArcOut(transitions[9], places[11], 1),
            new ArcOut(transitions[10], places[1], 1)
        };

        ArrayList<PetriSim> list = new ArrayList<>();
        list.add(new PetriSim(new PetriNet("conveyor", places, transitions, in, out)));
        new PetriObjModel(list).go(timeMod);

        int processed = places[11].getMark();
        System.out.printf("time: %.1f min%n", timeMod);
        System.out.printf("processed: %d%n", processed);

        int[] processIdx = { 1, 3, 5, 7, 9 };
        int[] queueIdx = { 1, 3, 5, 7, 9 };
        int[] moveIdx = { 2, 4, 6, 8, 10 };
        int[] freeIdx = { 2, 4, 6, 8, 10 };

        System.out.println();
        System.out.println("device load:");
        double totalLoad = 0;
        for (int k = 0; k < processIdx.length; k++) {
            double load = transitions[processIdx[k]].getMean();
            System.out.printf("device %d: %.4f%n", k + 1, load);
            totalLoad += load;
        }
        System.out.printf("mean busy devices: %.4f%n", totalLoad);

        System.out.println();
        System.out.println("mean queue length:");
        for (int k = 0; k < queueIdx.length; k++) {
            double q = places[queueIdx[k]].getMean();
            System.out.printf("queue %d: %.4f%n", k + 1, q);
        }

        double L = 0;
        for (int i : queueIdx) L += places[i].getMean();
        for (int i : processIdx) L += transitions[i].getMean();
        for (int i : moveIdx) L += transitions[i].getMean();
        double lambda = (double) processed / timeMod;
        double W = L / lambda;

        System.out.println();
        System.out.println("sojourn time (little's law):");
        System.out.printf("mean in system: %.4f%n", L);
        System.out.printf("throughput: %.4f parts/min%n", lambda);
        System.out.printf("mean sojourn time: %.4f min%n", W);

        System.out.println();
        System.out.println("verification:");
        for (int k = 0; k < freeIdx.length; k++) {
            double sum = places[freeIdx[k]].getMean() + transitions[processIdx[k]].getMean();
            System.out.printf("free + load, device %d: %.4f%n", k + 1, sum);
        }
        System.out.printf("throughput x mean service time: %.4f%n", lambda * 1.0);
        System.out.printf("mean busy devices: %.4f%n", totalLoad);
    }

    static PetriT det(String name, double delay, int priority) {
        return new PetriT(name, delay, priority);
    }

    static PetriT exp(String name, double mean, int priority) {
        PetriT t = new PetriT(name, mean, priority);
        t.setDistribution("exp", mean);
        return t;
    }
}
