package org.example;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        runEmployeeExample();
        System.out.println("\n Бой на арене ");
        runArenaExample();
    }

    private static void runEmployeeExample() {
        System.out.println(" Изменение зарплат ");

        Employee employee1 = new Employee("Диля", 80_000);
        Employee employee2 = new Employee("Мейси", 95_000);
        Employee employee3 = new Employee("Валерия", 110_000);

        HRManager hrManager = new HRManager("Виктор");

        hrManager.applySalaryChange(employee1);
        hrManager.applySalaryChange(employee2);
        hrManager.applySalaryChange(employee3);

        System.out.println("\n Итоговое состояние сотрудников:");
        System.out.println(employee1.getStatus());
        System.out.println(employee2.getStatus());
        System.out.println(employee3.getStatus());
    }

    private static void runArenaExample() {
        Warrior warrior1 = new Warrior("Геральд", 100);
        Warrior warrior2 = new Warrior("Боб", 100);
        Mage mage1 = new Mage("Долорес", 80, 30);
        Mage mage2 = new Mage("Мерлин", 80, 30);

        Arena arena = new Arena();
        arena.addParticipant(warrior1);
        arena.addParticipant(warrior2);
        arena.addParticipant(mage1);
        arena.addParticipant(mage2);

        arena.startBattle();

        System.out.println("\n Выжившие:");
        for (Character character : arena.getAliveParticipants()) {
            System.out.println(
                    character.getName() + " - здоровье: " + character.getHealth()
            );
        }

        System.out.println("Общее количество боёв: " + Arena.getTotalBattles());
    }
}


class Employee {
    private String name;
    private double salary;

    public Employee(String name, double salary) {
        this.name = name;
        this.salary = salary;
    }

    public String getName() {
        return name;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public String getStatus() {
        return "Сотрудник: " + name + ", зарплата: " + salary + " руб.";
    }
}

class HRManager {
    private String name;
    private final Random random = new Random();

    public HRManager(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public int rollDice() {
        return random.nextInt(1, 7);
    }

    public void applySalaryChange(Employee employee) {
        int diceResult = rollDice();
        boolean salaryChanged = diceResult == 3 || diceResult == 6;

        if (salaryChanged) {
            employee.setSalary(employee.getSalary() * 0.8);
        }

        System.out.println(
                "Эйчар " + name
                        + ", сотрудник " + employee.getName()
                        + ", бросок: " + diceResult
                        + ", зарплата изменена: " + (salaryChanged ? "да" : "нет")
                        + ", итоговая сумма: " + employee.getSalary() + " руб."
        );
    }
}


abstract class Character {
    private String name;
    private double health;

    public Character(String name, double health) {
        this.name = name;
        this.health = health;
    }

    public String getName() {
        return name;
    }

    public double getHealth() {
        return health;
    }

    public void setHealth(double health) {
        this.health = health;
    }

    public boolean isAlive() {
        return health > 0;
    }

    public abstract void attack(Character target);
}

class Warrior extends Character {
    private static final double DAMAGE = 15;
    private final Random random = new Random();

    public Warrior(String name, double health) {
        super(name, health);
    }

    public void attack(Character target) {
        double damage = DAMAGE;

        if (target instanceof Warrior) {
            damage *= 0.5;
        }
        target.setHealth(Math.max(0, target.getHealth() - damage));

        System.out.println(
                "Воин " + getName()
                        + " атакует " + Arena.getCharacterType(target)
                        + " " + target.getName()
                        + "! Урона нанесено: " + damage + "."
        );
    }
}

class Mage extends Character {
    private double mana;
    private final Random random = new Random();

    public Mage(String name, double health, double mana) {
        super(name, health);
        this.mana = mana;
    }

    public double getMana() {
        return mana;
    }

    public void setMana(double mana) {
        this.mana = mana;
    }


    public void attack(Character target) {
        if (mana < 10) {
            System.out.println(
                    "Маг " + getName() + " не может атаковать: мало маны!"
            );
            return;
        }

        int damage = random.nextInt(10, 26);
        mana -= 10;
        target.setHealth(Math.max(0, target.getHealth() - damage));

        System.out.println(
                "Маг " + getName()
                        + " атакует " + Arena.getCharacterType(target)
                        + " " + target.getName()
                        + "! Урона нанесено: " + damage + "."
        );
    }
}

class Arena {
    private static int totalBattles = 0;
    private final Random random = new Random();

    private final List<Character> participants;

    public Arena() {
        participants = new ArrayList<>();
    }

    public void addParticipant(Character character) {
        participants.add(character);
    }

    public static int getTotalBattles() {
        return totalBattles;
    }

    public List<Character> getAliveParticipants() {
        List<Character> alive = new ArrayList<>();

        for (Character participant : participants) {
            if (participant.isAlive()) {
                alive.add(participant);
            }
        }

        return alive;
    }

    public void startBattle() {
        totalBattles++;

        while (getAliveParticipants().size() >= 2) {
            double healthBeforeRound = getTotalHealth();

            for (Character attacker : participants) {
                if (!attacker.isAlive()) {
                    continue;
                }

                List<Character> targets = getAliveParticipants();
                targets.remove(attacker);

                if (targets.isEmpty()) {
                    break;
                }

                Character target = targets.get(
                        random.nextInt(targets.size())
                );

                attacker.attack(target);
            }

            if (getTotalHealth() >= healthBeforeRound) {
                break;
            }
        }

        List<Character> survivors = getAliveParticipants();

        if (survivors.size() == 1) {
            System.out.println("Победитель: " + survivors.get(0).getName());
        } else if (survivors.size() > 1) {
            System.out.println("Ничья: участники не могут атаковать");
        } else {
            System.out.println("Выживших нет");
        }
    }

    private double getTotalHealth() {
        double totalHealth = 0;

        for (Character participant : participants) {
            if (participant.isAlive()) {
                totalHealth += participant.getHealth();
            }
        }

        return totalHealth;
    }

    public static String getCharacterType(Character character) {
        if (character instanceof Warrior) {
            return "воина";
        }
        if (character instanceof Mage) {
            return "мага";
        }
        return "персонажа";
    }
}
