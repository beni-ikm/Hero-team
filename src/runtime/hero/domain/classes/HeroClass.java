package runtime.hero.domain.classes;

public enum HeroClass {

    WARRIOR(12),
    RANGER(10),
    MAGE(6),
    PRIEST(10);

    private int baseHp;

    HeroClass(int baseHp) {
        this.baseHp = baseHp;
    }

    public int getBaseHp() {
        return baseHp;
    }

}
