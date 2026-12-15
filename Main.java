package org.example;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;


interface Runnable {
    void run(int distance);
    int getRunSpeed();
}

interface Swimmable {
    void swim(int distance);
    int getSwimSpeed();
}

interface Flyable {
    void fly(int distance);
    int getFlySpeed();
}

interface Participant {
    String getName();
    int getEnergy();
    void restoreEnergy();
    String getType();
}

abstract class BaseParticipant implements Participant {
    protected final String name;
    protected int energy;

    protected BaseParticipant(String name, int energy) {
        if (energy < 0 || energy > 100) {
            throw new IllegalArgumentException("Энергия должна быть от 0 до 100.");
        }
        this.name = name;
        this.energy = energy;
    }

    public String getName() {
        return name;
    }

    public int getEnergy() {
        return energy;
    }

    public void restoreEnergy() {
        energy = 100;
    }

    protected void performAction(String action, int distance, int speed, int energyPer100Meters) {
        if (distance < 0) {
            throw new IllegalArgumentException("Дистанция не может быть отрицательной.");
        }

        int requiredEnergy = (int) Math.ceil(distance / 100.0) * energyPer100Meters;

        if (energy < requiredEnergy) {
            throw new IllegalStateException(
                    "Участник " + name + " не может выполнить действие: требуется "
                            + requiredEnergy + " энергии, доступно " + energy
            );
        }

        beforeAction();

        energy -= requiredEnergy;
        System.out.println(name + " выполняет действие: " + action
                + ", дистанция: " + distance + " м, скорость: " + speed
                + " м/с. Потрачено энергии: " + requiredEnergy);
    }

    protected void beforeAction() {
    }
}

class Robot extends BaseParticipant implements Runnable, Swimmable {
    private final int runSpeed;
    private final int swimSpeed;
    private final Random random = new Random();

    public Robot(String name, int energy, int runSpeed, int swimSpeed) {
        super(name, energy);
        this.runSpeed = runSpeed;
        this.swimSpeed = swimSpeed;
    }

    public String getType() {
        return "Робот";
    }

    public int getRunSpeed() {
        return runSpeed;
    }

    public int getSwimSpeed() {
        return swimSpeed;
    }

    public void run(int distance) {
        performAction("бег", distance, runSpeed, 10);
    }

    public void swim(int distance) {
        performAction("плавание", distance, swimSpeed, 10);
    }

    protected void beforeAction() {
        if (random.nextInt(100) < 10) {
            throw new RuntimeException(
                    "У участника " + name + " произошёл отказ механизма!"
            );
        }
    }
}

class Dog extends BaseParticipant implements Runnable, Swimmable {
    private final int runSpeed;
    private final int swimSpeed;

    public Dog(String name, int energy, int runSpeed, int swimSpeed) {
        super(name, energy);
        this.runSpeed = runSpeed;
        this.swimSpeed = swimSpeed;
    }

    public String getType() {
        return "Собака";
    }

    public int getRunSpeed() {
        return runSpeed;
    }

    public int getSwimSpeed() {
        return swimSpeed;
    }

    public void run(int distance) {
        performAction("бег", distance, runSpeed, 15);
    }

    public void swim(int distance) {
        performAction("плавание", distance, swimSpeed, 15);
    }
}

class Duck extends BaseParticipant implements Runnable, Swimmable, Flyable {
    private final int runSpeed;
    private final int swimSpeed;
    private final int flySpeed;

    public Duck(String name, int energy, int runSpeed, int swimSpeed, int flySpeed) {


        super(name, energy);
        this.runSpeed = runSpeed;
        this.swimSpeed = swimSpeed;
        this.flySpeed = flySpeed;
    }

    public String getType() {
        return "Утка";
    }

    public int getRunSpeed() {
        return runSpeed;
    }

    public int getSwimSpeed() {
        return swimSpeed;
    }

    public int getFlySpeed() {
        return flySpeed;
    }

    public void run(int distance) {
        performAction("бег", distance, runSpeed, 8);
    }

    public void swim(int distance) {
        performAction("плавание", distance, swimSpeed, 8);
    }


    public void fly(int distance) {
        performAction("полёт", distance, flySpeed, 8);
    }
}

interface StageAction {
    void execute();
}

class Competition {
    private final List<Participant> participants = new ArrayList<>();
    private final List<Participant> disqualified = new ArrayList<>();
    private static int totalCompetitions = 0;

    public void addParticipant(Participant participant) {
        participants.add(participant);
    }

    public static int getTotalCompetitions() {
        return totalCompetitions;
    }

    public void runCompetition() {
        System.out.println("=== Начало соревнования ===");

        for (Participant participant : participants) {
            System.out.println("\nУчастник: " + participant.getName()
                    + " (" + participant.getType() + ")");

            runStage(participant, "Бег", participant instanceof Runnable,
                    () -> ((Runnable) participant).run(100));

            runStage(participant, "Плавание", participant instanceof Swimmable,
                    () -> ((Swimmable) participant).swim(100));

            runStage(participant, "Полёт", participant instanceof Flyable,
                    () -> ((Flyable) participant).fly(100));
        }

        printResults();
        totalCompetitions++;
    }

    private void runStage(
            Participant participant,
            String stageName,
            boolean supported,
            StageAction action
    ) {
        System.out.println("\nЭтап: " + stageName);

        if (disqualified.contains(participant)) {
            System.out.println(participant.getName() + " дисквалифицирован");
            printState(participant);
            return;
        }

        if (!supported) {
            System.out.println(participant.getName()
                    + " не умеет выполнять действие: " + stageName.toLowerCase() + ".");
            printState(participant);
            return;
        }

        try {
            action.execute();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
            disqualified.add(participant);
        } catch (UnsupportedOperationException e) {
            System.out.println(e.getMessage());
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
            disqualified.add(participant);
        } finally {
            printState(participant);
        }
    }

    private void printState(Participant participant) {
        System.out.println("Состояние: " + participant.getName()
                + ", энергия: " + participant.getEnergy());
    }

    private void printResults() {
        System.out.println("Результаты соревнования!!");

        List<Participant> survivors = new ArrayList<>();

        for (Participant participant : participants) {
            if (disqualified.contains(participant)) {
                System.out.println("Дисквалифицирован: " + participant.getName());
            } else {
                survivors.add(participant);
                System.out.println("Выжил: " + participant.getName()
                        + ", энергия: " + participant.getEnergy());
            }
        }

        if (survivors.isEmpty()) {
            System.out.println("Победителя нет: все дисквалифицированы");
            return;
        }


        Participant winner = survivors.get(0);
        for (Participant participant : survivors) {
            if (participant.getEnergy() > winner.getEnergy()) {
                winner = participant;
            }
        }

        System.out.println("Победитель: " + winner.getName()
                + ", энергия: " + winner.getEnergy());
    }
}

public class Main {
    public static void main(String[] args) {
        Robot robot = new Robot("Робот1", 100, 12, 5);
        Dog dog = new Dog("Собака1", 80, 8, 3);
        Duck duck = new Duck("Утка1", 60, 2, 4, 10);

        Competition competition = new Competition();
        competition.addParticipant(robot);
        competition.addParticipant(dog);
        competition.addParticipant(duck);

        competition.runCompetition();

        try {
            if (dog instanceof Flyable) {
                ((Flyable) dog).fly(100);
            } else {
                throw new UnsupportedOperationException(
                        "Участник " + dog.getName()
                                + " не умеет выполнять действие: полёт."
                );
            }
        } catch (UnsupportedOperationException e) {
            System.out.println("\nОбработка неподдерживаемого действия:");
            System.out.println(e.getMessage());
        }

        System.out.println("\nВсего проведено соревнований: "
                + Competition.getTotalCompetitions());
    }
}

