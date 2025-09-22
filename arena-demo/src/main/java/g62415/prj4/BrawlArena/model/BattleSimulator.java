package g62415.prj4.BrawlArena.model;

import java.util.Random;

/**
 * The BattleSimulator class simulates a battle between two teams of Brawlers.
 * It handles attack, defense, team selection, and score calculation.
 */
public class BattleSimulator {

    private final Random random = new Random();
    private Team firstTeam;
    private Team secondTeam;
    private int scoreFirstTeam;
    private int scoreSecondTeam;

    /**
     * Constructor that initializes the teams for the battle.
     * @param firstTeam The first team.
     * @param secondTeam The second team.
     */
    public BattleSimulator(Team firstTeam, Team secondTeam) {
        this.firstTeam = firstTeam;
        this.secondTeam = secondTeam;
        scoreFirstTeam = 0;
        scoreSecondTeam = 0;
    }

    /**
     * Randomly chooses which team will start.
     * @param team1 The first team.
     * @param team2 The second team.
     */
    public void choiceTeam(Team team1, Team team2) {
        System.out.println("Who begins? " + team1.getName() + " or " + team2.getName());
        int randomInt = random.nextInt(2);
        this.firstTeam = randomInt == 0 ? team1 : team2;
        this.secondTeam = randomInt == 0 ? team2 : team1;
        System.out.println("First team is " + firstTeam.getName());
    }

    /**
     * Handles an attack by one brawler on another.
     * @param attacker The attacking brawler.
     * @param defender The defending brawler.
     * @param randmValForAttack The random value used to calculate the attack.
     */
    public void attack(Brawler attacker, Brawler defender, int randmValForAttack) {
        int attackDamage = random.nextInt(20);
        int attackDifference = Math.abs(randmValForAttack - attackDamage);
        double damageMultiplier;
        if (attackDifference == 0) {
            damageMultiplier = 2.0; // perfect match
        } else if (attackDifference <= 3) {
            damageMultiplier = 1.5; // close to perfect
        } else if (attackDifference <= 7) {
            damageMultiplier = 1.0; // moderate difference
        } else if (attackDifference <= 12) {
            damageMultiplier = 0.5; // significant difference
        } else {
            damageMultiplier = 0.2; // large difference
        }
        int finalDamage = (int) (attacker.getAttackDamage() * damageMultiplier);

        attacker.attack(finalDamage, defender);
    }

    /**
     * Handles the defense action of a brawler.
     * @param defender The defending brawler.
     * @param randmValForDefender The random value used to calculate the defense.
     */
    public void defense(Brawler defender, int randmValForDefender) {
        double healthBonus;
        int healthDefender = random.nextInt(10);
        int healthDifference = Math.abs(randmValForDefender - healthDefender);

        if (healthDifference == 0) {
            healthBonus = 1.5; // perfect match
        } else if (healthDifference == 1) {
            healthBonus = 1.3; // close to perfect
        } else {
            healthBonus = 1; // no match
        }
        defender.moreHealth(healthBonus);
    }

    /**
     * Checks if a team has been defeated.
     * @param team The team to check.
     * @return true if the team is defeated, false otherwise.
     */
    private boolean isTeamDefeated(Team team) {
        for (Brawler brawler : team.getBrawlers()) {
            if (brawler.isAlive()) {
                return false;
            }
        }
        return true;
    }

    public void calculScore(){
        if (isBattleOver()){
            if (isTeamDefeated(firstTeam)) { // the firsteam loose all his brawler
                scoreSecondTeam += 2;
            } else if (!firstTeam.getBrawler1().isAlive() || !firstTeam.getBrawler2().isAlive()) { //loose one brawler
                scoreSecondTeam += 1;
            }
            if (isTeamDefeated(secondTeam)) {
                scoreFirstTeam += 2;
            } else if (!secondTeam.getBrawler1().isAlive() || !secondTeam.getBrawler2().isAlive()) {
                scoreFirstTeam += 1;
            }
        }
    }


    /**
     * Determines if the battle is over.
     * @return true if either team has been defeated, false otherwise.
     */
    public boolean isBattleOver() {
        return isTeamDefeated(firstTeam) || isTeamDefeated(secondTeam);
    }

    /**
     * Gets the winning team of the battle.
     * @return The winning team, or null if the battle is not over.
     */
    public Team getWinner() {
        if (isTeamDefeated(firstTeam)) {
            return secondTeam;
        } else if (isTeamDefeated(secondTeam)) {
            return firstTeam;
        }
        return null; // Match is not over
    }

    /**
     * Changes a brawler for the first team.
     */
    public void changeBrawlerFirstTeam() {
        firstTeam.changeBrawler();
    }

    /**
     * Changes a brawler for the second team.
     */
    public void changeBrawlerSecondTeam() {
        secondTeam.changeBrawler();
    }

    /**
     * Gets the first team.
     * @return The first team.
     */
    public Team getFirstTeam() {
        return firstTeam;
    }

    /**
     * Gets the second team.
     * @return The second team.
     */
    public Team getSecondTeam() {
        return secondTeam;
    }

    /**
     * Gets the score of the first team.
     * @return The score of the first team.
     */
    public int getScoreFirstTeam() {
        return scoreFirstTeam;
    }

    /**
     * Gets the score of the second team.
     * @return The score of the second team.
     */
    public int getScoreSecondTeam() {
        return scoreSecondTeam;
    }
}
