import java.util.ArrayList;
import petriobj.*;

public class Task3 {

    public static void main(String[] args) throws Exception {
        final double timeMod = 100.0;
        final int runs = 1000;

        Result r = run(timeMod);

        System.out.printf("time: %.0f weeks%n%n", timeMod);
        System.out.printf("served: %d%n", r.served);
        System.out.printf("lost: %d%n", r.lost);
        System.out.printf("backorders remaining: %d%n", r.backorder);
        System.out.printf("mean stock level: %.4f%n", r.meanStock);
        System.out.printf("mean time between lost sales: %.4f weeks%n", r.lost > 0 ? timeMod / r.lost : Double.MAX_VALUE);
        System.out.printf("lost sale rate: %.4f per week%n", r.lost / timeMod);
        System.out.printf("service level: %.4f%%%n", (100.0 * r.served) / (r.served + r.lost));

        System.out.println();
        System.out.println("verification:");
        System.out.printf("served + lost + backorders: %d%n", r.served + r.lost + r.backorder);
        System.out.printf("delivered: %d%n", r.delivered);
        System.out.printf("final stock: %d%n", r.stock);
        System.out.printf("72 + delivered - served: %d%n", 72 + r.delivered - r.served);

        double sumServed = 0,
            sumLost = 0,
            sumStock = 0,
            sumLevel = 0;
        for (int i = 0; i < runs; i++) {
            Result x = run(timeMod);
            sumServed += x.served;
            sumLost += x.lost;
            sumStock += x.meanStock;
            sumLevel += (100.0 * x.served) / (x.served + x.lost);
        }

        System.out.println();
        System.out.printf("mean of %d runs:%n", runs);
        System.out.printf("served: %.2f%n", sumServed / runs);
        System.out.printf("lost: %.2f%n", sumLost / runs);
        System.out.printf("mean stock level: %.4f%n", sumStock / runs);
        System.out.printf("mean time between lost sales: %.4f weeks%n", timeMod / (sumLost / runs));
        System.out.printf("service level: %.4f%%%n", sumLevel / runs);
    }

    static Result run(double timeMod) throws Exception {
        PetriP.initNext();
        PetriT.initNext();
        ArcIn.initNext();
        ArcOut.initNext();

        // prettier-ignore
        PetriP[] places = {
            new PetriP("source", 1),
            new PetriP("demand", 0),
            new PetriP("stock", 72),
            new PetriP("backorder", 0),
            new PetriP("review_gen", 1),
            new PetriP("review_event", 0),
            new PetriP("on_order", 0),
            new PetriP("served", 0),
            new PetriP("lost", 0)
        };

        // prettier-ignore
        PetriT[] transitions = {
            exp("arrive", 0.2, 1),
            det("sell", 0, 2),
            fork("lost_sale", 0.8, 1),
            fork("backorder", 0.2, 1),
            det("review", 4, 1),
            new OrderTransition("place_order", 2, 3, 6),
            det("delivery", 3, 1),
            det("fulfill", 0, 3)
        };

        transitions[6].setMoments(true);

        // prettier-ignore
        ArcIn[] in = {
            new ArcIn(places[0], transitions[0], 1),
            new ArcIn(places[1], transitions[1], 1), new ArcIn(places[2], transitions[1], 1),
            new ArcIn(places[1], transitions[2], 1),
            new ArcIn(places[1], transitions[3], 1),
            new ArcIn(places[4], transitions[4], 1),
            new ArcIn(places[5], transitions[5], 1),
            new ArcIn(places[6], transitions[6], 1),
            new ArcIn(places[3], transitions[7], 1), new ArcIn(places[2], transitions[7], 1)
        };

        // prettier-ignore
        ArcOut[] out = {
            new ArcOut(transitions[0], places[1], 1), new ArcOut(transitions[0], places[0], 1),
            new ArcOut(transitions[1], places[7], 1),
            new ArcOut(transitions[2], places[8], 1),
            new ArcOut(transitions[3], places[3], 1),
            new ArcOut(transitions[4], places[5], 1), new ArcOut(transitions[4], places[4], 1),
            new ArcOut(transitions[5], places[6], 1),
            new ArcOut(transitions[6], places[2], 1),
            new ArcOut(transitions[7], places[7], 1)
        };

        ArrayList<PetriSim> list = new ArrayList<>();
        list.add(new WeightedSim(new PetriNet("inventory", places, transitions, in, out)));
        new PetriObjModel(list).go(timeMod);

        Result r = new Result();
        r.served = places[7].getMark();
        r.lost = places[8].getMark();
        r.backorder = places[3].getMark();
        r.stock = places[2].getMark();
        r.meanStock = places[2].getMean();
        r.delivered = transitions[6].getOutMoments().size();
        return r;
    }

    static class Result {

        int served, lost, backorder, stock, delivered;
        double meanStock;
    }

    static PetriT det(String name, double delay, int priority) {
        return new PetriT(name, delay, priority);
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

class OrderTransition extends PetriT {

    private static final int CONTROL_LEVEL = 72;
    private static final int ORDER_POINT = 18;
    private static final int ARC_QUANTITY = 1;

    private final int stockIdx;
    private final int backorderIdx;
    private final int onOrderIdx;

    OrderTransition(String name, int stockIdx, int backorderIdx, int onOrderIdx) {
        super(name, 0.0, 1);
        this.stockIdx = stockIdx;
        this.backorderIdx = backorderIdx;
        this.onOrderIdx = onOrderIdx;
    }

    @Override
    public void actOut(PetriP[] places, double t) {
        int stock = places[stockIdx].getMark();
        int back = places[backorderIdx].getMark();
        int onOrder = places[onOrderIdx].getMark();
        int q = 0;
        if (stock + onOrder <= ORDER_POINT) {
            q = Math.max(0, CONTROL_LEVEL - stock - back - onOrder);
        }
        super.actOut(places, t);
        places[onOrderIdx].increaseMark(q - ARC_QUANTITY);
    }
}

class WeightedSim extends PetriSim {

    WeightedSim(PetriNet net) {
        super(net);
    }

    @Override
    public PetriT doConflikt(ArrayList<PetriT> transitions) {
        int priority = transitions.get(0).getPriority();
        ArrayList<PetriT> group = new ArrayList<>();
        double total = 0;
        for (PetriT t : transitions) {
            if (t.getPriority() == priority) {
                group.add(t);
                total += t.getProbability();
            }
        }
        double r = Math.random() * total;
        double sum = 0;
        for (PetriT t : group) {
            sum += t.getProbability();
            if (r < sum) return t;
        }
        return group.get(group.size() - 1);
    }
}
