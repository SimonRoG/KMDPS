import petri.*;

public class Task1 {

    public static void main(String[] args) {
        final int INF = Integer.MAX_VALUE;
        final double timeMod = 1000.0;

        // prettier-ignore
        Place[] places = {
            new Place("generator", 1),
            new Place("queue1", 0),
            new Place("free1", 1),
            new Place("queue2", 0),
            new Place("free2", 1),
            new Place("queue3", 0),
            new Place("free3", 1),
            new Place("queue4", 0),
            new Place("free4", 1),
            new Place("queue5", 0),
            new Place("free5", 1),
            new Place("processed", 0)
        };

        // prettier-ignore
        Transition[] transitions = {
            new Transition("generation", 0.25, false, 1, 1, new int[]{0}, new int[]{0, 1}),
            new Transition("process1", 1.0, true, 2, 1, new int[]{1, 2}, new int[]{2, 11}),
            new Transition("move1-2", 1.0, false, 1, INF, new int[]{1}, new int[]{3}),
            new Transition("process2", 1.0, true, 2, 1, new int[]{3, 4}, new int[]{4, 11}),
            new Transition("move2-3", 1.0, false, 1, INF, new int[]{3}, new int[]{5}),
            new Transition("process3", 1.0, true, 2, 1, new int[]{5, 6}, new int[]{6, 11}),
            new Transition("move3-4", 1.0, false, 1, INF, new int[]{5}, new int[]{7}),
            new Transition("process4", 1.0, true, 2, 1, new int[]{7, 8}, new int[]{8, 11}),
            new Transition("move4-5", 1.0, false, 1, INF, new int[]{7}, new int[]{9}),
            new Transition("process5", 1.0, true, 2, 1, new int[]{9, 10}, new int[]{10, 11}),
            new Transition("return", 5.0, false, 1, INF, new int[]{9}, new int[]{1})
        };

        new PetriSim(places, transitions).go(timeMod);

        int processed = places[11].mark;
        System.out.printf("time: %.1f min%n", timeMod);
        System.out.printf("processed: %d%n", processed);

        int[] processIdx = { 1, 3, 5, 7, 9 };
        int[] queueIdx = { 1, 3, 5, 7, 9 };
        int[] moveIdx = { 2, 4, 6, 8, 10 };

        System.out.println();
        System.out.println("device load:");
        double totalLoad = 0;
        for (int k = 0; k < processIdx.length; k++) {
            double load = transitions[processIdx[k]].getMean(timeMod);
            System.out.printf("device %d: %.4f%n", k + 1, load);
            totalLoad += load;
        }
        System.out.printf("mean busy devices: %.4f%n", totalLoad);

        System.out.println();
        System.out.println("mean queue length:");
        for (int k = 0; k < queueIdx.length; k++) {
            double q = places[queueIdx[k]].getMean(timeMod);
            System.out.printf("queue %d: %.4f%n", k + 1, q);
        }

        double L = 0;
        for (int i : queueIdx) L += places[i].getMean(timeMod);
        for (int i : processIdx) L += transitions[i].getMean(timeMod);
        for (int i : moveIdx) L += transitions[i].getMean(timeMod);
        double lambda = (double) processed / timeMod;
        double W = L / lambda;

        System.out.println();
        System.out.println("sojourn time (little's law):");
        System.out.printf("mean in system: %.4f%n", L);
        System.out.printf("throughput: %.4f parts/min%n", lambda);
        System.out.printf("mean sojourn time: %.4f min%n", W);
    }
}
