import java.io.*;
import java.util.ArrayList;

public class Main {

    static void run(String file, ArrayList<Element> list) throws IOException {
        new File("res").mkdirs();
        PrintStream orig = System.out;
        try (PrintStream ps = new PrintStream("res/" + file)) {
            System.setOut(ps);
            new Model(list).simulate(1000.0);
        } finally {
            System.setOut(orig);
        }
        System.out.println("res/" + file);
    }

    static ArrayList<Element> chain(double dCreate, double dProcess, int maxQ) {
        Element.resetIds();
        Create c = new Create(dCreate);
        Process p1 = new Process(dProcess),
            p2 = new Process(dProcess),
            p3 = new Process(dProcess);
        Despose d = new Despose();
        c.setName("CREATE");
        p1.setName("PROCESS1");
        p2.setName("PROCESS2");
        p3.setName("PROCESS3");
        d.setName("DESPOSE");
        c.setDistribution("exp");
        p1.setDistribution("exp");
        p2.setDistribution("exp");
        p3.setDistribution("exp");
        p1.setMaxqueue(maxQ);
        p2.setMaxqueue(maxQ);
        p3.setMaxqueue(maxQ);
        c.setNextElement(p1);
        p1.setNextElement(p2);
        p2.setNextElement(p3);
        p3.setNextElement(d);
        ArrayList<Element> list = new ArrayList<>();
        list.add(c);
        list.add(p1);
        list.add(p2);
        list.add(p3);
        list.add(d);
        return list;
    }

    public static void main(String[] args) throws IOException {
        // Завдання 1+2: CREATE -> PROCESS, середнє завантаження
        {
            Element.resetIds();
            Create c = new Create(2.0);
            Process p = new Process(1.0);
            c.setName("CREATE");
            p.setName("PROCESS");
            c.setDistribution("exp");
            p.setDistribution("exp");
            p.setMaxqueue(5);
            c.setNextElement(p);
            ArrayList<Element> list = new ArrayList<>();
            list.add(c);
            list.add(p);
            run("task1_2.txt", list);
        }

        // Завдання 3: ланцюг CREATE -> PROCESS1 -> PROCESS2 -> PROCESS3 -> DESPOSE
        run("task3.txt", chain(1.0, 0.5, 5));

        // Завдання 4: верифікація з різними параметрами
        {
            new File("res").mkdirs();
            PrintStream orig = System.out;
            try (PrintStream ps = new PrintStream("res/task4.txt")) {
                System.setOut(ps);
                double[][] params = {
                    { 1.0, 0.3, 10 },
                    { 1.0, 0.8, 10 },
                    { 0.5, 0.8, 10 },
                    { 1.0, 0.8, 1 },
                };
                for (double[] par : params) {
                    System.out.println("dCreate = " + par[0] + " dProcess = " + par[1] + " maxQ = " + (int) par[2]);
                    new Model(chain(par[0], par[1], (int) par[2])).simulate(1000.0);
                }
            } finally {
                System.setOut(orig);
            }
            System.out.println("res/task4.txt");
        }

        // Завдання 5: PROCESS1 з двома каналами
        {
            ArrayList<Element> list = chain(1.0, 0.5, 5);
            ((Process) list.get(1)).setNumDevices(2);
            run("task5.txt", list);
        }

        // Завдання 6: імовірнісна маршрутизація PROCESS1 -> PROCESS2 (60%) або PROCESS3 (40%)
        {
            Element.resetIds();
            Create c = new Create(1.0);
            Process p1 = new Process(0.5),
                p2 = new Process(0.5),
                p3 = new Process(0.5);
            Despose d = new Despose();
            c.setName("CREATE");
            p1.setName("PROCESS1");
            p2.setName("PROCESS2");
            p3.setName("PROCESS3");
            d.setName("DESPOSE");
            c.setDistribution("exp");
            p1.setDistribution("exp");
            p2.setDistribution("exp");
            p3.setDistribution("exp");
            p1.setMaxqueue(5);
            p2.setMaxqueue(5);
            p3.setMaxqueue(5);
            c.setNextElement(p1);
            p1.setNextElements(new Element[] { p2, p3 }, new double[] { 0.6, 0.4 });
            p2.setNextElement(d);
            p3.setNextElement(d);
            ArrayList<Element> list = new ArrayList<>();
            list.add(c);
            list.add(p1);
            list.add(p2);
            list.add(p3);
            list.add(d);
            run("task6.txt", list);
        }
    }
}
