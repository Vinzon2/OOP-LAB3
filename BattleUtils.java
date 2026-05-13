import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Utility class for the Dice Battle Arena.
 *
 * <p>Provides static helper methods for rolling dice, calculating damage,
 * formatting combat messages, and shuffling turn order.  Every public method
 * is fully documented with Javadoc so students can see how to write
 * professional-grade API documentation.
 *
 * <p><b>Java API classes demonstrated in this file:</b>
 * <ul>
 *   <li>{@link java.util.Random}      — dice rolls and random target selection</li>
 *   <li>{@link java.util.Arrays}      — sorting / describing multi-dice rolls</li>
 *   <li>{@link java.util.Collections} — shuffling turn order each round</li>
 *   <li>{@link java.lang.Math}        — clamping and rounding damage values</li>
 *   <li>{@link java.lang.String}      — building formatted combat messages</li>
 * </ul>
 *
 * <p><b>Overloaded methods (≥ 3 distinct signatures):</b>
 * <ol>
 *   <li>{@link #rollDice(int)}              — roll one die with N sides</li>
 *   <li>{@link #rollDice(int, int)}         — roll multiple dice, return sum</li>
 *   <li>{@link #rollDice(int, int, Random)} — roll multiple dice, caller-supplied RNG</li>
 *   <li>{@link #calcDamage(int, int)}                   — base formula</li>
 *   <li>{@link #calcDamage(int, int, String)}           — with attack-type modifier</li>
 *   <li>{@link #calcDamage(int, int, String, boolean)}  — with critical-hit flag</li>
 *   <li>{@link #formatAttackMessage(String, String, int)}          — basic message</li>
 *   <li>{@link #formatAttackMessage(String, String, int, String)}  — with attack-type label</li>
 * </ol>
 *
 * @author  DiceBattleArena
 * @version 1.0
 */
public class BattleUtils {

    // ---------------------------------------------------------------
    // Constants
    // ---------------------------------------------------------------

    /** Multiplier applied to damage when a critical hit occurs. */
    public static final double CRIT_MULTIPLIER = 1.75;

    /**
     * Probability (0.0 – 1.0) that any given attack lands a critical hit.
     * Currently set to 15 %.
     */
    public static final double CRIT_CHANCE = 0.15;

    // ---------------------------------------------------------------
    // Shared Random instance
    // ---------------------------------------------------------------

    /**
     * Package-level shared {@link Random} instance.
     * All overloads that do NOT receive an explicit {@code Random} use this.
     *
     * <p>Using a single instance is more efficient than constructing a new
     * {@code Random} on every call (noted in the official {@code java.util.Random}
     * Javadoc: constructing many instances in quick succession may give
     * correlated seeds).
     */
    private static final Random SHARED_RNG = new Random();

    // ---------------------------------------------------------------
    // Private constructor — utility class should not be instantiated
    // ---------------------------------------------------------------

    /** Prevents instantiation of this utility class. */
    private BattleUtils() {}

    // ---------------------------------------------------------------
    //  OVERLOADED METHOD FAMILY 1: rollDice
    // ---------------------------------------------------------------

    /**
     * Rolls <em>one</em> die with the given number of sides using the shared RNG.
     *
     * <p>Internally calls {@link Random#nextInt(int)} with the bound equal to
     * {@code sides}, then adds 1 so the result is in the range
     * {@code [1, sides]} inclusive.
     *
     * @param sides number of faces on the die (must be ≥ 2)
     * @return a random integer in {@code [1, sides]}
     * @throws IllegalArgumentException if {@code sides} < 2
     *
     * @see Random#nextInt(int)
     */
    public static int rollDice(int sides) {
        if (sides < 2) throw new IllegalArgumentException("A die must have at least 2 sides.");
        // Random.nextInt(bound) returns [0, bound); +1 shifts to [1, sides]
        return SHARED_RNG.nextInt(sides) + 1;
    }

    /**
     * Rolls {@code count} dice, each with {@code sides} faces, and returns
     * their <em>sum</em> using the shared RNG.
     *
     * <p>The individual results are stored in an {@code int[]} array and then
     * sorted with {@link Arrays#sort(int[])} before summing.  Sorting is
     * intentionally included here to satisfy the {@code Arrays} requirement
     * and also lets us log the rolls in ascending order.
     *
     * @param count number of dice to roll (must be ≥ 1)
     * @param sides number of faces per die (must be ≥ 2)
     * @return the sum of all dice results
     * @throws IllegalArgumentException if {@code count} < 1
     *
     * @see Arrays#sort(int[])
     */
    public static int rollDice(int count, int sides) {
        return rollDice(count, sides, SHARED_RNG);
    }

    /**
     * Rolls {@code count} dice with {@code sides} faces using a
     * <em>caller-supplied</em> {@link Random} instance, and returns the sum.
     *
     * <p>This overload exists so callers can provide a seeded {@code Random}
     * for deterministic (reproducible) tests.  The individual rolls are
     * sorted via {@link Arrays#sort(int[])} before being summed.
     *
     * @param count  number of dice (≥ 1)
     * @param sides  faces per die (≥ 2)
     * @param rng    the {@link Random} instance to use for generation
     * @return sum of all {@code count} dice
     * @throws IllegalArgumentException if {@code count} < 1
     *
     * @see Arrays#sort(int[])
     * @see Arrays#toString(int[])
     */
    public static int rollDice(int count, int sides, Random rng) {
        if (count < 1) throw new IllegalArgumentException("Must roll at least 1 die.");
        if (sides < 2) throw new IllegalArgumentException("A die must have at least 2 sides.");

        int[] rolls = new int[count];
        for (int i = 0; i < count; i++) {
            rolls[i] = rng.nextInt(sides) + 1;
        }

        // Arrays.sort — mutates the array in-place; O(n log n) dual-pivot quicksort
        // (discovered from official java.util.Arrays Javadoc)
        Arrays.sort(rolls);

        // Arrays.toString — creates a human-readable "[1, 3, 5]" representation
        // (discovered from official java.util.Arrays Javadoc)
        System.out.println("    🎲 Rolls (sorted): " + Arrays.toString(rolls));

        int sum = 0;
        for (int r : rolls) sum += r;
        return sum;
    }

    // ---------------------------------------------------------------
    //  OVERLOADED METHOD FAMILY 2: calcDamage
    // ---------------------------------------------------------------

    /**
     * Calculates base damage from a dice roll and the attacker's power.
     *
     * <p>Formula: {@code damage = roll * attackPower / 10}, clamped to a
     * minimum of {@code 1} so an attack always deals at least 1 point.
     *
     * <p>{@link Math#max(int, int)} enforces the floor of 1
     * (discovered from the official {@code java.lang.Math} Javadoc).
     *
     * @param roll        total from rolling dice
     * @param attackPower the fighter's attack-power stat
     * @return final damage value (≥ 1)
     */
    public static int calcDamage(int roll, int attackPower) {
        int raw = roll * attackPower / 10;
        // Math.max — clamp minimum damage to 1
        return Math.max(1, raw);
    }

    /**
     * Calculates damage with an attack-type modifier applied.
     *
     * <p>Supported attack types (case-insensitive):
     * <ul>
     *   <li>{@code "normal"}  — 1.0× multiplier</li>
     *   <li>{@code "power"}   — 1.5× multiplier (heavy, slow strike)</li>
     *   <li>{@code "swift"}   — 0.7× multiplier (fast, lower damage)</li>
     *   <li>{@code "magic"}   — 1.3× multiplier (arcane burst)</li>
     * </ul>
     *
     * <p>Uses {@link String#toLowerCase()} to normalise the input
     * (discovered from the official {@code java.lang.String} Javadoc).
     *
     * @param roll        total from rolling dice
     * @param attackPower the fighter's attack-power stat
     * @param attackType  one of {@code "normal"}, {@code "power"},
     *                    {@code "swift"}, or {@code "magic"}
     * @return final damage value (≥ 1)
     */
    public static int calcDamage(int roll, int attackPower, String attackType) {
        // String.toLowerCase() — normalises input so "POWER" == "power"
        double multiplier = switch (attackType.toLowerCase()) {
            case "power" -> 1.5;
            case "swift" -> 0.7;
            case "magic" -> 1.3;
            default      -> 1.0;   // "normal" or anything unrecognised
        };

        // Math.round(double) — converts the floating-point result to the
        // nearest integer (discovered from java.lang.Math Javadoc)
        int raw = (int) Math.round(roll * attackPower / 10.0 * multiplier);
        return Math.max(1, raw);
    }

    /**
     * Calculates damage with both an attack-type modifier and a critical-hit flag.
     *
     * <p>When {@code isCrit} is {@code true}, the result of the type-modified
     * damage is multiplied by {@link #CRIT_MULTIPLIER} (1.75×).
     *
     * <p>Uses {@link Math#min(int, int)} to cap maximum single-hit damage at
     * {@code 999} — a safeguard against absurdly high attack-power values
     * (discovered pattern from the {@code java.lang.Math} Javadoc examples).
     *
     * @param roll        total from rolling dice
     * @param attackPower the fighter's attack-power stat
     * @param attackType  attack type string (see two-argument overload)
     * @param isCrit      {@code true} to apply the critical-hit multiplier
     * @return final damage value in {@code [1, 999]}
     */
    public static int calcDamage(int roll, int attackPower, String attackType, boolean isCrit) {
        int base = calcDamage(roll, attackPower, attackType);
        if (isCrit) {
            base = (int) Math.round(base * CRIT_MULTIPLIER);
        }
        // Math.min — cap damage ceiling at 999
        return Math.min(999, base);
    }

    // ---------------------------------------------------------------
    //  OVERLOADED METHOD FAMILY 3: formatAttackMessage
    // ---------------------------------------------------------------

    /**
     * Formats a basic attack message with attacker, defender, and damage.
     *
     * <p>Uses {@link String#format(String, Object...)} with padding specifiers
     * for consistent console alignment.
     *
     * @param attackerName name of the attacker
     * @param defenderName name of the defender
     * @param damage       damage dealt
     * @return formatted message string
     */
    public static String formatAttackMessage(String attackerName,
                                              String defenderName,
                                              int damage) {
        // String.format with %-12s — pads names to 12 chars for alignment
        return String.format("  ⚔  %-12s attacks %-12s for %3d damage!",
                             attackerName, defenderName, damage);
    }

    /**
     * Formats an attack message that also names the type of attack used.
     *
     * <p>Uses {@link String#toUpperCase()} (discovered from the official
     * {@code java.lang.String} Javadoc) to make the attack-type label stand out.
     *
     * @param attackerName name of the attacker
     * @param defenderName name of the defender
     * @param damage       damage dealt
     * @param attackType   the type of attack (will be uppercased in output)
     * @return formatted message string with attack-type label
     */
    public static String formatAttackMessage(String attackerName,
                                              String defenderName,
                                              int damage,
                                              String attackType) {
        // String.toUpperCase() — highlights the attack type in the log
        String label = "[" + attackType.toUpperCase() + "]";
        return String.format("  ⚔  %-12s %s attacks %-12s for %3d damage!",
                             attackerName, label, defenderName, damage);
    }

    // ---------------------------------------------------------------
    //  Turn-order shuffler
    // ---------------------------------------------------------------

    /**
     * Shuffles the supplied list of fighters in-place to randomise turn order.
     *
     * <p>Delegates to {@link Collections#shuffle(List)} which uses the
     * Fisher–Yates algorithm internally (discovered from the official
     * {@code java.util.Collections} Javadoc).
     *
     * @param fighters the list to shuffle (modified in-place)
     * @see Collections#shuffle(List)
     */
    public static void shuffleTurnOrder(List<Fighter> fighters) {
        // Collections.shuffle — randomly permutes the list (Fisher–Yates)
        Collections.shuffle(fighters);
    }

    // ---------------------------------------------------------------
    //  Critical-hit check
    // ---------------------------------------------------------------

    /**
     * Determines whether the current attack is a critical hit.
     *
     * <p>Uses {@link Random#nextDouble()} which returns a value in
     * {@code [0.0, 1.0)}.  A crit occurs when the value is less than
     * {@link #CRIT_CHANCE} (15 %).
     *
     * @return {@code true} if the attack should be treated as a critical hit
     * @see Random#nextDouble()
     */
    public static boolean isCriticalHit() {
        // Random.nextDouble() — returns uniform double in [0.0, 1.0)
        return SHARED_RNG.nextDouble() < CRIT_CHANCE;
    }

    // ---------------------------------------------------------------
    //  Random target picker
    // ---------------------------------------------------------------

    /**
     * Picks a random <em>living</em> opponent from the arena fighters,
     * excluding the fighter whose turn it currently is.
     *
     * <p>Builds a temporary {@code ArrayList} of eligible targets and then
     * uses {@link Random#nextInt(int)} to pick one uniformly at random.
     *
     * @param fighters   all fighters still tracked by the arena
     * @param attacker   the fighter who is attacking (excluded from targets)
     * @return a randomly chosen living opponent, or {@code null} if none exist
     */
    public static Fighter pickRandomTarget(List<Fighter> fighters, Fighter attacker) {
        // ArrayList — dynamic list, preferred over array because size is unknown
        List<Fighter> targets = new java.util.ArrayList<>();
        for (Fighter f : fighters) {
            if (f != attacker && !f.isDefeated()) {
                targets.add(f);
            }
        }
        if (targets.isEmpty()) return null;
        // Random.nextInt(bound) — pick index in [0, size)
        return targets.get(SHARED_RNG.nextInt(targets.size()));
    }

    // ---------------------------------------------------------------
    //  Console decoration helpers
    // ---------------------------------------------------------------

    /**
     * Prints a decorated section divider to {@code System.out}.
     *
     * <p>Uses {@link String#repeat(int)} (a Java 11 addition discovered
     * while reading the {@code java.lang.String} Javadoc) to produce the
     * line without an explicit loop.
     *
     * @param char_  the character to repeat
     * @param length total width of the divider
     */
    public static void printDivider(char char_, int length) {
        // String.valueOf(char) + String.repeat(n) — Java 11 String API
        System.out.println(String.valueOf(char_).repeat(length));
    }

    /**
     * Prints a centred, banner-style title to {@code System.out}.
     *
     * <p>Calculates padding with {@link Math#max(int, int)} so that a title
     * longer than {@code width} never produces negative padding.
     *
     * @param title the text to centre
     * @param width total line width for centring
     */
    public static void printBanner(String title, int width) {
        int padding = Math.max(0, (width - title.length()) / 2);
        // String.repeat — pad spaces left of title
        System.out.println(" ".repeat(padding) + title);
    }
}
