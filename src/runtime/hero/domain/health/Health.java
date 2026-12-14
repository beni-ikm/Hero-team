package runtime.hero.domain.health;

public class Health {

    private int maxHealth;
    private int currentHealth;

    public Health (int maxHealth) {
        maxHealth = Math.max(1, maxHealth);
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
    }

    public void takeDamage(int takenDamage) {
        currentHealth = Math.max((currentHealth - takenDamage), 0);
    }

    public void gainHealth (int healed) {
        currentHealth = Math.min((currentHealth + healed), maxHealth);
    }

    public void increaseMaxHealth(int amount) {
        if (amount > 0) {
            maxHealth += amount;
            currentHealth += amount;
        }
    }

    public void restoreToMaximum() {
        currentHealth = maxHealth;
    }

    public int getMaxHealth () {
        return maxHealth;
    }

    public int getCurrentHealth() {
        return currentHealth;
    }
}
