package org.dreeam.leaf.config.modules.opt;

import org.dreeam.leaf.config.ConfigCategory;
import org.dreeam.leaf.config.ConfigModule;
import org.dreeam.leaf.config.annotations.ConfigClassInfo;
import org.dreeam.leaf.config.annotations.ConfigInfo;
import org.dreeam.leaf.config.annotations.DoNotLoad;

/**
 * Minemora specific tuning knobs.
 * <p>
 * Every option here defaults to the exact vanilla / upstream value, so installing
 * the patches that read them changes nothing until a value is actually set.
 */
@ConfigClassInfo(category = ConfigCategory.PERF, name = "minemora")
public class MinemoraTweaks implements ConfigModule {

    /** Paper's EAR uses a hardcoded 3 here. Pufferfish uses 20. */
    @ConfigInfo(name = "inactive-goal-selector-interval", comments = """
        How often, in ticks, the goal selector of an EAR-inactive mob is updated.
        Paper hardcodes 3, Pufferfish uses 20. Only affects mobs that entity
        activation range already decided not to tick fully, so higher values trade
        reaction time of far away mobs for tick time. 1 disables the throttle.""")
    private static int rawInactiveGoalSelectorInterval = 3;

    /** Vanilla AcquirePoi.SCAN_RANGE. */
    @ConfigInfo(name = "villager-home-search-radius", comments = """
        Radius in blocks used by SetClosestHomeAsWalkTarget when a villager walks
        back to its bed. Vanilla is 48 (AcquirePoi.SCAN_RANGE). This runs for every
        villager during the REST activity, so on servers with large villager
        populations it is one of the heaviest POI lookups of the night.
        A villager whose bed is further away than this will not walk back to it.""")
    private static int rawVillagerHomeSearchRadius = 48;

    /** Vanilla AcquirePoi.SCAN_RANGE. */
    @ConfigInfo(name = "villager-breeding-bed-search-radius", comments = """
        Radius in blocks used by VillagerMakeLove to claim a vacant bed for the baby.
        Vanilla is 48 (AcquirePoi.SCAN_RANGE). Lowering this below the distance
        between your breeders and their spare beds will stop them from breeding.""")
    private static int rawVillagerBreedingBedSearchRadius = 48;

    /** Goal selector ticks between two MoveThroughVillageGoal#canUse attempts. 0 or 1 disables the gate. */
    @ConfigInfo(name = "move-through-village-interval", comments = """
        Goal selector ticks between two MoveThroughVillageGoal#canUse attempts.
        That check is one of the most expensive in vanilla: RandomPos#generateRandomPos
        runs ten iterations, each performing a radius 10 PoiManager#find, followed by up
        to three full A* passes. 0 or 1 keeps vanilla behaviour, 20 matches the scale of
        performance.entity-goal.start-tick-chance. Redundant with the back-off below for
        mobs that keep failing, so only raise it if the profiler still shows the goal.""")
    private static int rawMoveThroughVillageInterval = 0;

    /** Ticks to wait after the first failed MoveThroughVillageGoal#canUse. 0 disables the back-off. */
    @ConfigInfo(name = "move-through-village-retry-min", comments = """
        Ticks to wait before retrying MoveThroughVillageGoal#canUse after it fails once.
        A mob that cannot reach a village POI fails for a reason that does not change
        within a tick, so re-running the full search every tick is wasted work.
        The delay doubles on every consecutive failure up to the maximum below and
        resets as soon as the check succeeds. 0 disables the back-off entirely,
        which restores exact vanilla behaviour. 20 is a good starting value.""")
    private static int rawMoveThroughVillageRetryMin = 0;

    /** Upper bound of the exponential back-off. */
    @ConfigInfo(name = "move-through-village-retry-max", comments = """
        Upper bound, in ticks, of the MoveThroughVillageGoal back-off. A permanently
        stuck mob settles here. Worst case latency for a mob that becomes able to reach
        a village again is this value.""")
    private static int rawMoveThroughVillageRetryMax = 200;

    public static @DoNotLoad int inactiveGoalSelectorInterval = 3;
    public static @DoNotLoad int villagerHomeSearchRadius = 48;
    public static @DoNotLoad int villagerBreedingBedSearchRadius = 48;
    public static @DoNotLoad int moveThroughVillageInterval = 0;
    public static @DoNotLoad int moveThroughVillageRetryMin = 0;
    public static @DoNotLoad int moveThroughVillageRetryMax = 200;

    @Override
    public void onLoaded() {
        inactiveGoalSelectorInterval = Math.max(1, rawInactiveGoalSelectorInterval);
        villagerHomeSearchRadius = Math.max(1, rawVillagerHomeSearchRadius);
        villagerBreedingBedSearchRadius = Math.max(1, rawVillagerBreedingBedSearchRadius);
        moveThroughVillageInterval = Math.max(0, rawMoveThroughVillageInterval);
        moveThroughVillageRetryMin = Math.max(0, rawMoveThroughVillageRetryMin);
        moveThroughVillageRetryMax = Math.max(moveThroughVillageRetryMin, rawMoveThroughVillageRetryMax);
    }
}
