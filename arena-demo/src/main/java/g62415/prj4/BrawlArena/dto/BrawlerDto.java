package g62415.prj4.BrawlArena.dto;

import g62415.prj4.BrawlArena.model.Rarity;

import static java.lang.String.valueOf;

public record BrawlerDto(
    int id,
    String name,
    int health,
    int attackDamage,
    int superDamage,
    Rarity rarity
) {
    public String getName() {
        return name;
    }

    public int getHealth() {
        return health;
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
}