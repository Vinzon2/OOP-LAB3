import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** 
 * Entry point for the <strong>Dice Battle Arena</strong>.
 *
 * <p>This driver class:
 * <ol>
 *   <li>Greets the player and reads fighter names from {@code stdin}.</li>
 *   <li>Creates {@link Fighter} objects and adds them to an
 *       {@link ArrayList}.</li>
 *   <li>Runs the main battle loop: each round every living fighter attacks
 *       a randomly selected opponent.</li>
 *   <li>After each attack the human player may choose the attack type
 *       ({@code normal / power / swift / magic}) for their own fighter.</li>
 *   <li>Displays the results when only one fighter remains.</li>
 * </ol>
 *
 * <p><b>Java API classes demonstrated:</b>
 * <ul>
 *   <li>{@link java.util.ArrayList} — dynamic roster of fighters</li>
 *   <li>{@link java.util.Scanner}   — reading player input from {@code stdin}</li>
 *   <li>{@link java.lang.String}    — formatting all console output</li>
 *   <li>{@link java.lang.Math}      — used indirectly via {@link BattleUtils}</li>
 *   <li>{@link java.util.Random}    — used inside {@link BattleUtils}</li>
 *   <li>{@link java.util.Arrays}    — used inside {@link BattleUtils#rollDice(int,int)}</li>
 *   <li>{@link java.util.Collections} — turn-order shuffle in {@link BattleUtils}</li>
 * </ul>
 *
 * @author  DiceBattleArena
 * @version 1.0
 */
public class Main {

    // ---------------------------------------------------------------
    // Configuration constants
    // ---------------------------------------------------------------

    /** Width used for banner and divider lines in the console. */
    private static final int CONSOLE_WIDTH = 60;

    /** Number of sides on the standard attack die. */
    private static final int DIE_SIDES = 6;

    /** Number of dice rolled per attack. */
    private static final int DICE_COUNT = 2;

    /** The name given to the human player's fighter. */
    private static String playerName;

    // ---------------------------------------------------------------
    // Main entry point
    // ---------------------------------------------------------------

    /**
     * Starts the Dice Battle Arena mga mego.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {

        // Scanner — reads keyboard input from standard input stream
        // (discovered from java.util.Scanner Javadoc:
        //  Scanner(InputStream) constructor accepts System.in)
        Scanner scanner = new Scanner(System.in);

        printIntro();

        // ── 1. Build the fighter roster ─────────────────────────────
        // ArrayList — dynamically sized list, grows as fighters are added
        List<Fighter> fighters = new ArrayList<>();

        System.out.print("Enter YOUR fighter's name: ");
        // Scanner.nextLine() — reads a full line including spaces
        playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) playerName = "Hero";

        // Player fighter: balanced stats
        fighters.add(new Fighter(playerName, 100, 12));

        // CPU fighters with varied stats
        fighters.add(new Fighter("Iron Golem",   120, 9));
        fighters.add(new Fighter("Shadow Rogue",  80, 15));
        fighters.add(new Fighter("Fire Drake",   110, 11));

        System.out.println();
        printRoster(fighters);

        // ── 2. Battle loop ───────────────────────────────────────────
        int round = 1;

        // Loop continues as long as more than one fighter is alive
        while (countAlive(fighters) > 1) {

            BattleUtils.printDivider('═', CONSOLE_WIDTH);
            BattleUtils.printBanner("⚔   ROUND " + round + "   ⚔", CONSOLE_WIDTH);
            BattleUtils.printDivider('─', CONSOLE_WIDTH);

            // Shuffle turn order each round with Collections.shuffle (via BattleUtils)
            BattleUtils.shuffleTurnOrder(fighters);

            for (Fighter attacker : fighters) {

                // Skip defeated fighters — they cannot act
                if (attacker.isDefeated()) continue;

                // Pick a random living opponent
                Fighter target = BattleUtils.pickRandomTarget(fighters, attacker);
                if (target == null) break;  // No valid targets — battle over

                System.out.println();
                System.out.println("  🗡  " + attacker.getName() + "'s turn →  targeting "
                                    + target.getName());

                // ── Choose attack type ──────────────────────────────
                String attackType;
                if (attacker.getName().equals(playerName)) {
                    attackType = promptAttackType(scanner);
                } else {
                    attackType = randomCpuAttackType();
                    System.out.println("  💡  " + attacker.getName()
                                       + " chooses: " + attackType.toUpperCase());
                }

                // ── Roll dice (2d6) ─────────────────────────────────
                System.out.println("  🎯  Rolling " + DICE_COUNT + "d" + DIE_SIDES + "...");
                // rollDice(int, int) overload — multiple dice, returns sum
                int roll = BattleUtils.rollDice(DICE_COUNT, DIE_SIDES);

                // ── Check for critical hit ──────────────────────────
                boolean isCrit = BattleUtils.isCriticalHit();

                // ── Calculate damage using the 3-arg overload ───────
                // calcDamage(roll, attackPower, attackType, isCrit)
                int damage = BattleUtils.calcDamage(
                        roll, attacker.getAttackPower(), attackType, isCrit);

                // ── Apply damage ────────────────────────────────────
                target.takeDamage(damage);

                // ── Format and print combat message ─────────────────
                // formatAttackMessage 4-arg overload — includes attack type
                String msg = BattleUtils.formatAttackMessage(
                        attacker.getName(), target.getName(), damage, attackType);
                System.out.println(msg);

                if (isCrit) {
                    System.out.println("  💥  CRITICAL HIT! (×" + BattleUtils.CRIT_MULTIPLIER + ")");
                }

                // Log the action in each fighter's personal combat log
                attacker.log("Round " + round + ": dealt " + damage
                              + " (" + attackType + ")" + (isCrit ? " [CRIT]" : "")
                              + " to " + target.getName());
                target.log("Round " + round + ": received " + damage
                            + " from " + attacker.getName()
                            + (isCrit ? " [CRIT]" : ""));

                // ── Print target's updated HP bar ───────────────────
                System.out.println("  📊  " + target.getName()
                                   + " " + target.buildHpBar(20));

                // ── Check if target is defeated ─────────────────────
                if (target.isDefeated()) {
                    System.out.println();
                    System.out.println("  ☠   " + target.getName()
                                       + " has been DEFEATED!");
                }

                // Pause slightly to let the reader follow the action
                pause(350);

                // If only one fighter is alive after this attack, end the round early
                if (countAlive(fighters) <= 1) break;
            }

            System.out.println();
            printRoster(fighters);
            round++;
        }

        // ── 3. Declare the winner ────────────────────────────────────
        BattleUtils.printDivider('═', CONSOLE_WIDTH);
        BattleUtils.printBanner("🏆   BATTLE OVER   🏆", CONSOLE_WIDTH);
        BattleUtils.printDivider('═', CONSOLE_WIDTH);

        Fighter winner = getWinner(fighters);
        if (winner != null) {
            System.out.println();
            System.out.println("  👑  THE WINNER IS: " + winner.getName().toUpperCase() + "!");
            System.out.println("      Survived with " + winner.getHp()
                               + " / " + winner.getMaxHp() + " HP remaining.");
        }

        // ── 4. Print individual combat logs ──────────────────────────
        System.out.println();
        BattleUtils.printBanner("── COMBAT LOGS ──", CONSOLE_WIDTH);

        for (Fighter f : fighters) {
            System.out.println();
            // String.format — left-justify name in 15-char field
            System.out.println(String.format("  %-15s (%s)",
                    f.getName(), f.isDefeated() ? "DEFEATED" : "VICTOR"));
            for (String entry : f.getCombatLog()) {
                System.out.println("    • " + entry);
            }
        }

        BattleUtils.printDivider('═', CONSOLE_WIDTH);
        System.out.println("  Thanks for playing the Dice Battle Arena!");
        scanner.close();
    }

    // ---------------------------------------------------------------
    // Helper methods
    // ---------------------------------------------------------------

    /**
     * Prints the game introduction banner.
     */
    private static void printIntro() {
        BattleUtils.printDivider('═', CONSOLE_WIDTH);
        BattleUtils.printBanner("⚔  DICE  BATTLE  ARENA  ⚔", CONSOLE_WIDTH);
        BattleUtils.printDivider('═', CONSOLE_WIDTH);
        System.out.println("  Welcome, challenger!");
        System.out.println("  Defeat all opponents to claim the Arena throne.");
        System.out.println("  Choose your attack wisely — or die trying.");
        BattleUtils.printDivider('─', CONSOLE_WIDTH);
        System.out.println();
    }

    /**
     * Prints a formatted roster of all fighters with their current HP bars.
     *
     * @param fighters list of all fighters (alive and defeated)
     */
    private static void printRoster(List<Fighter> fighters) {
        System.out.println("  FIGHTER ROSTER:");
        BattleUtils.printDivider('─', CONSOLE_WIDTH);
        for (Fighter f : fighters) {
            // Fighter.toString() uses String.format internally
            System.out.println("  " + f);
        }
        BattleUtils.printDivider('─', CONSOLE_WIDTH);
        System.out.println();
    }

    /**
     * Prompts the human player to choose an attack type via {@link Scanner}.
     *
     * <p>Keeps prompting until a valid option is entered.
     * Uses {@link String#trim()} and {@link String#toLowerCase()} on the input
     * (both discovered from the official {@code java.lang.String} Javadoc).
     *
     * @param scanner the {@link Scanner} attached to {@code System.in}
     * @return a valid attack-type string: {@code "normal"}, {@code "power"},
     *         {@code "swift"}, or {@code "magic"}
     */
    private static String promptAttackType(Scanner scanner) {
        System.out.println("  Choose attack type:");
        System.out.println("    [1] normal  — balanced (1.0×)");
        System.out.println("    [2] power   — heavy    (1.5×)");
        System.out.println("    [3] swift   — fast     (0.7×)");
        System.out.println("    [4] magic   — arcane   (1.3×)");
        System.out.print("  Your choice (1-4 or name): ");

        // Scanner.nextLine() — reads the full input line
        String input = scanner.nextLine().trim().toLowerCase();

        return switch (input) {
            case "1", "normal"  -> "normal";
            case "2", "power"   -> "power";
            case "3", "swift"   -> "swift";
            case "4", "magic"   -> "magic";
            default -> {
                System.out.println("  ⚠  Unrecognised input — defaulting to NORMAL.");
                yield "normal";
            }
        };
    }

    /**
     * Returns a random attack type for a CPU-controlled fighter.
     *
     * <p>Uses {@link BattleUtils#rollDice(int)} (1d4) to pick uniformly
     * from the four attack types.
     *
     * @return one of {@code "normal"}, {@code "power"}, {@code "swift"},
     *         or {@code "magic"}
     */
    private static String randomCpuAttackType() {
        // rollDice(int) overload — single die, 4 sides → result in [1,4]
        int roll = BattleUtils.rollDice(4);
        return switch (roll) {
            case 1  -> "normal";
            case 2  -> "power";
            case 3  -> "swift";
            default -> "magic";
        };
    }

    /**
     * Counts the number of fighters who are still alive.
     *
     * @param fighters the full fighter list
     * @return count of non-defeated fighters
     */
    private static int countAlive(List<Fighter> fighters) {
        int count = 0;
        for (Fighter f : fighters) {
            if (!f.isDefeated()) count++;
        }
        return count;
    }

    /**
     * Returns the last surviving fighter, or {@code null} if none remain.
     *
     * @param fighters the full fighter list
     * @return the winning {@link Fighter}, or {@code null}
     */
    private static Fighter getWinner(List<Fighter> fighters) {
        for (Fighter f : fighters) {
            if (!f.isDefeated()) return f;
        }
        return null;
    }

    /**
     * Pauses execution for {@code millis} milliseconds to pace the output.
     *
     * <p>Wraps {@link Thread#sleep(long)} in a try-catch as required by the
     * checked {@link InterruptedException}.
     *
     * @param millis number of milliseconds to sleep
     */
    private static void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();  // restore interrupt status
        }
    }
}
