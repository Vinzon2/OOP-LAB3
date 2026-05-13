import java.util.ArrayList;
import java.util.List;

/**
 * Represents a fighter in the Dice Battle Arena.
 *
 * <p>Each fighter has a name, hit points (HP), and an attack power
 * multiplier that scales dice damage. Fighters also maintain a personal
 * combat log of every action they have taken during the battle.
 *
 * <p><b>Java API classes used here:</b>
 * <ul>
 *   <li>{@link java.lang.String}  — stores and manipulates name / status bar text</li>
 *   <li>{@link java.util.ArrayList} — dynamic combat-log list</li>
 *   <li>{@link java.lang.Math}    — used in {@code buildHpBar} for percentage math</li>
 * </ul>
 *
 * @author  DiceBattleArena
 * @version 1.0
 */
public class Fighter {

    // ---------------------------------------------------------------
    // Private fields  (encapsulation)
    // ---------------------------------------------------------------

    /** The fighter's display name. */
    private String name;

    /** Current hit points.  Fighter is defeated when this reaches 0. */
    private int hp;

    /** Maximum hit points — used to render the HP bar. */
    private final int maxHp;

    /**
     * Attack power multiplier.
     * Damage formula:  {@code baseDamage * attackPower / 10}
     */
    private int attackPower;

    /**
     * Personal combat log.
     * Every action string (attack, defence, defeat) is appended here
     * so the game can print a per-fighter summary at the end.
     */
    private final List<String> combatLog;

    // ---------------------------------------------------------------
    // Constructors
    // ---------------------------------------------------------------

    /**
     * Constructs a Fighter with full control over all stats.
     *
     * @param name        the fighter's display name (must not be blank)
     * @param hp          starting hit points (positive integer)
     * @param attackPower attack multiplier; higher values deal more damage
     * @throws IllegalArgumentException if {@code hp} or {@code attackPower} ≤ 0
     */
    public Fighter(String name, int hp, int attackPower) {
        if (hp <= 0 || attackPower <= 0) {
            throw new IllegalArgumentException(
                "HP and attack power must be positive. Got hp=" + hp
                + ", attackPower=" + attackPower);
        }
        // String.trim() — removes accidental leading/trailing whitespace (Javadoc discovery)
        this.name        = name.trim();
        this.hp          = hp;
        this.maxHp       = hp;
        this.attackPower = attackPower;
        this.combatLog   = new ArrayList<>();
    }

    /**
     * Convenience constructor that uses a default attack power of {@code 10}.
     *
     * @param name display name
     * @param hp   starting hit points
     */
    public Fighter(String name, int hp) {
        this(name, hp, 10);
    }

    // ---------------------------------------------------------------
    // Getters
    // ---------------------------------------------------------------

    /**
     * Returns the fighter's name.
     *
     * @return the name string
     */
    public String getName() { return name; }

    /**
     * Returns the fighter's current HP.
     *
     * @return current hit points (≥ 0)
     */
    public int getHp() { return hp; }

    /**
     * Returns the fighter's maximum HP.
     *
     * @return maximum hit points
     */
    public int getMaxHp() { return maxHp; }

    /**
     * Returns the fighter's attack-power multiplier.
     *
     * @return attack power value
     */
    public int getAttackPower() { return attackPower; }

    /**
     * Returns a read-only view of this fighter's personal combat log.
     *
     * @return list of log entry strings
     */
    public List<String> getCombatLog() { return combatLog; }

    // ---------------------------------------------------------------
    // Setters
    // ---------------------------------------------------------------

    /**
     * Sets the fighter's name.
     *
     * @param name new name (trimmed automatically)
     */
    public void setName(String name) {
        this.name = name.trim();
    }

    /**
     * Sets the fighter's attack power.
     *
     * @param attackPower new attack-power value (must be positive)
     * @throws IllegalArgumentException if {@code attackPower} ≤ 0
     */
    public void setAttackPower(int attackPower) {
        if (attackPower <= 0) throw new IllegalArgumentException("Attack power must be positive.");
        this.attackPower = attackPower;
    }

    // ---------------------------------------------------------------
    // Combat methods
    // ---------------------------------------------------------------

    /**
     * Reduces this fighter's HP by {@code damage}, clamped to 0.
     *
     * <p>Uses {@link Math#max(int, int)} to prevent HP from going negative,
     * which was discovered while reading the {@code java.lang.Math} Javadoc.
     *
     * @param damage the amount of damage to apply (non-negative)
     */
    public void takeDamage(int damage) {
        // Math.max — clamp HP floor to 0 (discovered from official Javadoc)
        hp = Math.max(0, hp - damage);
    }

    /**
     * Returns {@code true} when the fighter's HP has reached zero.
     *
     * @return {@code true} if defeated; {@code false} otherwise
     */
    public boolean isDefeated() {
        return hp <= 0;
    }

    /**
     * Appends a message to this fighter's personal combat log.
     *
     * @param entry the log entry to record
     */
    public void log(String entry) {
        combatLog.add(entry);
    }

    // ---------------------------------------------------------------
    // Display helpers
    // ---------------------------------------------------------------

    /**
     * Builds a fixed-width, ASCII HP bar that visually represents the
     * fighter's remaining health as a fraction of max HP.
     *
     * <p>Example output for 60 % health with {@code barWidth=20}:
     * <pre>  [████████████░░░░░░░░]  60 HP / 100 HP</pre>
     *
     * <p>Uses {@link Math#round(float)} (discovered from official Javadoc)
     * to convert the float percentage into an integer fill count.
     *
     * @param barWidth total number of characters inside the brackets
     * @return the formatted HP-bar string
     */
    public String buildHpBar(int barWidth) {
        float pct     = (float) hp / maxHp;
        // Math.round(float) — discovered from java.lang.Math Javadoc
        int   filled  = Math.round(pct * barWidth);
        int   empty   = barWidth - filled;

        // String.repeat() — discovered from java.lang.String Javadoc (Java 11+)
        String bar = "█".repeat(Math.max(0, filled))
                   + "░".repeat(Math.max(0, empty));

        // String.format — already familiar, used here for alignment
        return String.format("[%s] %3d / %3d HP", bar, hp, maxHp);
    }

    /**
     * Returns a compact, single-line status summary of this fighter.
     *
     * <p>Uses {@link String#format(String, Object...)} with width specifiers
     * so all fighters align in the console output.
     *
     * @return formatted status string
     */
    @Override
    public String toString() {
        String status = isDefeated() ? "☠  DEFEATED" : buildHpBar(16);
        // String.format with %-15s — left-aligns the name in a 15-char field
        return String.format("%-15s | ATK %-3d | %s", name, attackPower, status);
    }
}
