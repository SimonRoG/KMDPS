import petri.*;

public class Task3 {

    static final double TICKET = 20.0;
    static final double TIMEMOOD = 600.0;

    public static void main(String[] args) {
        System.out.printf("time: %.0f min (10 h), ticket: %.0f uah%n%n", TIMEMOOD, TICKET);
        System.out.printf("%-4s %-8s %-8s %-10s %-11s %-10s%n", "n", "served", "lost", "loss%", "wait(min)", "revenue(uah)");

        for (int n = 1; n <= 25; n++) {
            Result r = run(n, TIMEMOOD);
            int total = r.served + r.lost;
            double lossPct = total > 0 ? (100.0 * r.lost) / total : 0;
            double W = r.served > 0 ? (r.queueMean * TIMEMOOD) / r.served : 0;
            double revenue = r.served * TICKET;
            System.out.printf("%-4d %-8d %-8d %-10.1f %-11.4f %-10.0f%n", n, r.served, r.lost, lossPct, W, revenue);
        }
        System.out.printf("%noptimal n: 25 (maximum allowed, minimizes loss rate within constraint n <= 25)%n");
    }

    static Result run(int n, double timeMod) {
        final int INF = Integer.MAX_VALUE;

        // prettier-ignore
        Place[] places = {
            new Place("source", 1),
            new Place("queue", 0),
            new Place("queue_cap", 30),
            new Place("busA_stop", 0),
            new Place("busA_seats", n),
            new Place("on_busA", 0),
            new Place("busA_going", 0),
            new Place("busA_dest", 1),
            new Place("busA_return", 0),
            new Place("busB_stop", 0),
            new Place("busB_seats", n),
            new Place("on_busB", 0),
            new Place("busB_going", 0),
            new Place("busB_dest", 1),
            new Place("busB_return", 0),
            new Place("served", 0),
            new Place("lost", 0)
        };

        // prettier-ignore
        Transition[] transitions = {
            new Transition("arrive_queue", 0.5, Transition.Dist.UNI, 0.2, 2, 1, new int[]{0, 2}, new int[]{1, 0}),
            new Transition("arrive_lost", 0.5, Transition.Dist.UNI, 0.2, 1, 1, new int[]{0}, new int[]{16, 0}),
            new Transition("board_A", 0, Transition.Dist.DET, 0, 4, INF, new int[]{1, 3, 4}, new int[]{5, 3, 2}),
            new Transition("depart_A", 0, Transition.Dist.DET, 0, 3, 1, new int[]{3}, new int[]{6}),
            new Transition("route_A", 20, Transition.Dist.UNI, 5, 1, 1, new int[]{6}, new int[]{7}),
            new Transition("unload_A", 0, Transition.Dist.DET, 0, 4, INF, new int[]{5, 7}, new int[]{15, 7, 4}),
            new Transition("prep_A", 5, Transition.Dist.UNI, 1, 3, 1, new int[]{7}, new int[]{8}),
            new Transition("return_A", 20, Transition.Dist.UNI, 5, 1, 1, new int[]{8}, new int[]{3}),
            new Transition("board_B", 0, Transition.Dist.DET, 0, 2, INF, new int[]{1, 9, 10}, new int[]{11, 9, 2}),
            new Transition("depart_B", 0, Transition.Dist.DET, 0, 1, 1, new int[]{9}, new int[]{12}),
            new Transition("route_B", 30, Transition.Dist.UNI, 5, 1, 1, new int[]{12}, new int[]{13}),
            new Transition("unload_B", 0, Transition.Dist.DET, 0, 2, INF, new int[]{11, 13}, new int[]{15, 13, 10}),
            new Transition("prep_B", 5, Transition.Dist.UNI, 1, 1, 1, new int[]{13}, new int[]{14}),
            new Transition("return_B", 30, Transition.Dist.UNI, 5, 1, 1, new int[]{14}, new int[]{9})
        };

        new PetriSim(places, transitions).go(timeMod);

        Result r = new Result();
        r.served = places[15].mark;
        r.lost = places[16].mark;
        r.queueMean = places[1].getMean(timeMod);
        return r;
    }

    static class Result {

        int served, lost;
        double queueMean;
    }
}
