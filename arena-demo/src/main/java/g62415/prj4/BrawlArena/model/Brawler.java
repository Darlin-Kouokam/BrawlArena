package g62415.prj4.BrawlArena.model;

/**
 * Represents a brawler in the BrawlArena game.
 * A brawler has health, attack capabilities, a rarity, and an optional ID.
 */
public class Brawler {

    private int id;
    private String name;
    private int health;
    private int maxHealth;
    private int attackDamage;
    private int superDamage;
    private Rarity rarity;

    /**
     * Constructs a Brawler with a specified ID.
     *
     * @param id           The unique identifier.
     * @param name         The brawler's name.
     * @param health       The starting and maximum health.
     * @param attackDamage The base attack damage.
     * @param superDamage  The special ability damage.
     * @param rarity       The rarity of the brawler.
     */
    public Brawler(int id, String name, int health, int attackDamage, int superDamage, Rarity rarity) {
        this.id = id;
        this.name = name;
        this.health = health;
        this.maxHealth = health;
        this.attackDamage = attackDamage;
        this.superDamage = superDamage;
        this.rarity = rarity;
    }

    /**
     * Constructs a Brawler without a specific ID.
     */
    public Brawler(String name, int health, int attackDamage, int superDamage, Rarity rarity) {
        this(-1, name, health, attackDamage, superDamage, rarity);
    }

    /**
     * Reduces the brawler's health by a specified damage value.
     * Ensures health does not go below 0.
     *
     * @param damage The damage to apply.
     */
    public void takeDamage(double damage) {
        this.health = Math.max(0, (int) (this.health - damage));
    }

    /**
     * Checks whether the brawler is still alive.
     *
     * @return True if health > 0, false otherwise.
     */
    public Boolean isAlive() {
        return getHealth() > 0;
    }

    /**
     * Attacks a defender brawler and applies damage.
     *
     * @param damage   The damage to apply.
     * @param defender The brawler being attacked.
     * @throws BrawlArenaException if the defender is already dead.
     */
    public void attack(double damage, Brawler defender) {
        if (!defender.isAlive()) {
            throw new BrawlArenaException("Defender is already dead");
        }
        defender.takeDamage(damage);
    }

    /**
     * Increases the brawler's health based on a bonus multiplier.
     * Cannot exceed max health.
     *
     * @param healthBonus Multiplier (e.g., 1.3 adds 30% more health).
     */
    public void moreHealth(double healthBonus) {
        int healthToAdd = (int) (health * (healthBonus - 1));
        this.health = Math.min(this.health + healthToAdd, maxHealth);
    }

    // Getters and Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public int getAttackDamage() {
        return attackDamage;
    }

    public int getSuperDamage() {
        return superDamage;
    }

    public Rarity getRarity() {
        return rarity;
    }

    /**
     * Sets the current health to a specified value.
     *
     * @param health The new health value.
     */
    public void setHealth(int health) {
        this.health = health;
    }

    @Override
    public String toString() {
        return "Brawler{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", health=" + health +
                ", maxHealth=" + maxHealth +
                ", attackDamage=" + attackDamage +
                ", superDamage=" + superDamage +
                ", rarity=" + rarity +
                '}';
    }
}
