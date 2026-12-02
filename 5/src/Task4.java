import petri.*;

public class Task4 {

    public static void main(String[] args) {
        final double timeMod = 100.0;

        // prettier-ignore
        Place[] places = {
            new Place("source", 1),
            new Place("demand", 0),
            new Place("stock", 72),
            new Place("backorder", 0),
            new Place("review_gen", 1),
            new Place("review_event", 0),
            new Place("on_order", 0),
            new Place("served", 0),
            new Place("lost", 0)
        };

        final int INF = Integer.MAX_VALUE;

        // prettier-ignore
        Transition[] transitions = {
            new Transition("arrive", 0.2, Transition.Dist.EXP, 0, 1, 1, new int[]{0}, new int[]{1, 0}),
            new Transition("sell", 0, Transition.Dist.DET, 0, 2, INF, new int[]{1, 2}, new int[]{7}),
            new Transition("lost_sale", 0, Transition.Dist.DET, 0, 1, 0.8, INF, new int[]{1}, new int[]{8}),
            new Transition("backorder", 0, Transition.Dist.DET, 0, 1, 0.2, INF, new int[]{1}, new int[]{3}),
            new Transition("review", 4, Transition.Dist.DET, 0, 1, 1, new int[]{4}, new int[]{5, 4}),
            new OrderTransition(5, 2, 3, 6),
            new Transition("delivery", 3, Transition.Dist.DET, 0, 1, INF, new int[]{6}, new int[]{2}),
            new Transition("fulfill", 0, Transition.Dist.DET, 0, 3, INF, new int[]{3, 2}, new int[]{7})
        };

        new PetriSim(places, transitions).go(timeMod);

        int served = places[7].mark;
        int lost = places[8].mark;
        int backorder = places[3].mark;
        double meanStock = places[2].getMean(timeMod);
        double timeBetweenLost = lost > 0 ? timeMod / lost : Double.MAX_VALUE;

        System.out.printf("time: %.0f weeks%n%n", timeMod);
        System.out.printf("served: %d%n", served);
        System.out.printf("lost: %d%n", lost);
        System.out.printf("backorders remaining: %d%n", backorder);
        System.out.printf("mean stock level: %.4f%n", meanStock);
        System.out.printf("mean time between lost sales: %.4f weeks%n", timeBetweenLost);
        System.out.printf("lost sale rate: %.4f per week%n", (double) lost / timeMod);
        System.out.printf("service level: %.4f%%%n", (100.0 * served) / (served + lost));
    }
}

class OrderTransition extends Transition {

    private static final int CONTROL_LEVEL = 72;
    private static final int ORDER_POINT = 18;

    private final int stockIdx;
    private final int backorderIdx;
    private final int onOrderIdx;

    OrderTransition(int reviewEventIdx, int stockIdx, int backorderIdx, int onOrderIdx) {
        super("place_order", 0, Dist.DET, 0, 1, 1.0, 1, new int[] { reviewEventIdx }, new int[] {});
        this.stockIdx = stockIdx;
        this.backorderIdx = backorderIdx;
        this.onOrderIdx = onOrderIdx;
    }

    @Override
    public void actOut(Place[] places) {
        timeOuts.remove(0);
        int stock = places[stockIdx].mark;
        int back = places[backorderIdx].mark;
        int onOrder = places[onOrderIdx].mark;
        if (stock + onOrder <= ORDER_POINT) {
            int qty = Math.max(0, CONTROL_LEVEL - stock - back - onOrder);
            places[onOrderIdx].mark += qty;
        }
    }
}
