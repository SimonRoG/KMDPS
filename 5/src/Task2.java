import petri.*;

public class Task2 {

    public static void main(String[] args) {
        final double timeMod = 36000.0;

        System.out.printf("time: %.0f s (10 h)%n%n", timeMod);

        runStrategy1(timeMod);
        System.out.println();
        runStrategy2(timeMod);
    }

    static void runStrategy1(double timeMod) {
        final int INF = Integer.MAX_VALUE;
        final double std = Math.sqrt(2);

        // prettier-ignore
        Place[] places = {
            new Place("source", 1),
            new Place("arrival", 0),
            new Place("r1_free", 1),
            new Place("m1_queue", 0),
            new Place("m1_free", 3),
            new Place("m1_done", 0),
            new Place("r2_free", 1),
            new Place("m2_queue", 0),
            new Place("m2_free", 3),
            new Place("m2_done", 0),
            new Place("r3_free", 1),
            new Place("warehouse", 0)
        };

        // prettier-ignore
        Transition[] transitions = {
            new Transition("generate", 40, Transition.Dist.EXP, 0, 1, 1, new int[]{0}, new int[]{0, 1}),
            new Transition("transport_m1", 22, Transition.Dist.NRM, std, 1, 1, new int[]{1, 2}, new int[]{3, 2}),
            new Transition("process_m1", 60, Transition.Dist.NRM, 10, 1, INF, new int[]{3, 4}, new int[]{5, 4}),
            new Transition("transport_m2", 23, Transition.Dist.NRM, std, 1, 1, new int[]{5, 6}, new int[]{7, 6}),
            new Transition("process_m2", 100, Transition.Dist.EXP, 0, 1, INF, new int[]{7, 8}, new int[]{9, 8}),
            new Transition("transport_out", 21, Transition.Dist.NRM, std, 1, 1, new int[]{9, 10}, new int[]{11, 10})
        };

        new PetriSim(places, transitions).go(timeMod);

        int produced = places[11].mark;
        double tph = produced / (timeMod / 3600.0);
        double m1mean = transitions[2].getMean(timeMod);
        double m2mean = transitions[4].getMean(timeMod);

        System.out.println("strategy 1: dedicated robots");
        System.out.printf("parts produced: %d%n", produced);
        System.out.printf("throughput: %.2f parts/h%n", tph);
        System.out.printf("m1 mean busy: %.4f / 3  (utilization %.4f)%n", m1mean, m1mean / 3);
        System.out.printf("m2 mean busy: %.4f / 3  (utilization %.4f)%n", m2mean, m2mean / 3);
        System.out.printf("robot 1 utilization: %.4f%n", transitions[1].getMean(timeMod));
        System.out.printf("robot 2 utilization: %.4f%n", transitions[3].getMean(timeMod));
        System.out.printf("robot 3 utilization: %.4f%n", transitions[5].getMean(timeMod));
        System.out.printf("m1 queue: %.4f%n", places[3].getMean(timeMod));
        System.out.printf("m2 queue: %.4f%n", places[7].getMean(timeMod));

        double L = 0;
        for (int i = 1; i <= 10; i++) L += places[i].getMean(timeMod);
        for (Transition tr : transitions) L += tr.getMean(timeMod);
        double lambda = produced / timeMod;
        System.out.printf("mean in system: %.4f parts%n", L);
        System.out.printf("mean sojourn time: %.2f s%n", L / lambda);
    }

    static void runStrategy2(double timeMod) {
        final int INF = Integer.MAX_VALUE;
        final double std = Math.sqrt(2);

        // prettier-ignore
        Place[] places = {
            new Place("source", 1),
            new Place("arrival", 0),
            new Place("robots", 3),
            new Place("m1_queue", 0),
            new Place("m1_free", 3),
            new Place("m1_done", 0),
            new Place("m2_queue", 0),
            new Place("m2_free", 3),
            new Place("m2_done", 0),
            new Place("warehouse", 0)
        };

        // prettier-ignore
        Transition[] transitions = {
            new Transition("generate", 40, Transition.Dist.EXP, 0, 1, 1, new int[]{0}, new int[]{0, 1}),
            new Transition("transport_m1", 22, Transition.Dist.NRM, std, 1, INF, new int[]{1, 2}, new int[]{3, 2}),
            new Transition("process_m1", 60, Transition.Dist.NRM, 10, 1, INF, new int[]{3, 4}, new int[]{5, 4}),
            new Transition("transport_m2", 23, Transition.Dist.NRM, std, 1, INF, new int[]{5, 2}, new int[]{6, 2}),
            new Transition("process_m2", 100, Transition.Dist.EXP, 0, 1, INF, new int[]{6, 7}, new int[]{8, 7}),
            new Transition("transport_out", 21, Transition.Dist.NRM, std, 1, INF, new int[]{8, 2}, new int[]{9, 2})
        };

        new PetriSim(places, transitions).go(timeMod);

        int produced = places[9].mark;
        double tph = produced / (timeMod / 3600.0);
        double m1mean = transitions[2].getMean(timeMod);
        double m2mean = transitions[4].getMean(timeMod);
        double robotMean = transitions[1].getMean(timeMod) + transitions[3].getMean(timeMod) + transitions[5].getMean(timeMod);

        System.out.println("strategy 2: shared robots");
        System.out.printf("parts produced: %d%n", produced);
        System.out.printf("throughput: %.2f parts/h%n", tph);
        System.out.printf("m1 mean busy: %.4f / 3  (utilization %.4f)%n", m1mean, m1mean / 3);
        System.out.printf("m2 mean busy: %.4f / 3  (utilization %.4f)%n", m2mean, m2mean / 3);
        System.out.printf("robots mean busy: %.4f / 3  (utilization %.4f)%n", robotMean, robotMean / 3);
        System.out.printf("m1 queue: %.4f%n", places[3].getMean(timeMod));
        System.out.printf("m2 queue: %.4f%n", places[6].getMean(timeMod));

        double L = 0;
        for (int i = 1; i <= 8; i++) L += places[i].getMean(timeMod);
        for (Transition tr : transitions) L += tr.getMean(timeMod);
        double lambda = produced / timeMod;
        System.out.printf("mean in system: %.4f parts%n", L);
        System.out.printf("mean sojourn time: %.2f s%n", L / lambda);
    }
}
