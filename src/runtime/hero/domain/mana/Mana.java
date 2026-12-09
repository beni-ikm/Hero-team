package runtime.hero.domain.mana;

import runtime.hero.domain.exception.InvalidManaAmountException;

public class Mana {

    private int maxMana;
    private int currentMana;

    public Mana (int maxMana) {
        this.maxMana = maxMana;
        this.currentMana = maxMana;
    }

    public void replenishMana (int gainedMana) {
        currentMana = Math.max((currentMana + gainedMana), 0);
    }

    public boolean canCastSpell (int spellMana) {
        if (spellMana <= currentMana) {
            return true;
        }
        return false;
    }

    public void useMana (int spellMana) {
        if (!canCastSpell(spellMana)) {
            throw new InvalidManaAmountException();
        }
        currentMana = Math.max((currentMana - spellMana), 0);
    }

    public int getMaxMana () {
        return maxMana;
    }

    public int getCurrentMana () {
        return currentMana;
    }



}
