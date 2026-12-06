package common.pack.story;

import common.battle.StageBasis;
import common.util.unit.Form;


//what happened in one battle, filled while it runs, then checked against the medals
public class StoryBattleStats {

	//most units of the player on the field at once
	public int maxUnits = 0;
	//money spent on units and wallet upgrades, counted the way the battle does (100 times the money shown)
	public long moneySpent = 0;
	//frames the battle lasted
	public int frames = 0;
	public boolean cannonFired = false, baseDamaged = false, walletUpgraded = false;
	//set at battle start from the lineup and the switches
	public boolean powerupUsed = false, hasR = false, hasSR = false, hasSpecial = false, hasUber = false;
	//base health of the last frame, -1 before the first one
	private long lastBase = -1;

	/**
	 * Call once after the battle was made, before the first frame. Units the stage does not allow are ignored.
	 * @param flags the flags of the battle, bit 1 rich cat, bit 2 sniper
	 */
	public void startOf(StageBasis sb, int flags) {
		powerupUsed = (flags & 3) != 0;
		for (int i = 0; i < 2; i++)
			for (int j = 0; j < 5; j++) {
				Form f = sb.b.lu.fs[i][j];
				if (f == null || sb.elu.price[i][j] == -1)
					continue;
				int r = f.unit.rarity;
				hasSpecial |= r == 1;
				hasR |= r == 2;
				hasSR |= r == 3;
				hasUber |= r >= 4;
			}
	}

	//every frame while the enemy base stands (i hope this doesnt cause performance issues)
	public void tick(int units, long baseHealth, int time) {
		maxUnits = Math.max(maxUnits, units);
		frames = time;
		if (lastBase >= 0 && baseHealth < lastBase)
			baseDamaged = true;
		lastBase = baseHealth;
	}

	//a unit was deployed
	public void spawned(int price, int units) {
		moneySpent += price;
		maxUnits = Math.max(maxUnits, units);
	}

	//wallet upgrade bought
	public void walletUpgraded(int price) {
		walletUpgraded = true;
		moneySpent += price;
	}

	//@return true if the medal conditions are met by this battle
	public boolean passes(StoryMedalSlot slot) {
		switch (slot.type) {
			case StoryMedal.MAXCATS:
				return maxUnits <= slot.value;
			case StoryMedal.MONEYLIMIT:
				return moneySpent / 100 <= slot.value;
			case StoryMedal.NOCANNON:
				return !cannonFired;
			case StoryMedal.NODAMAGE:
				return !baseDamaged;
			case StoryMedal.NOPOWERUP:
				return !powerupUsed;
			case StoryMedal.NOR:
				return !hasR;
			case StoryMedal.NOSR:
				return !hasSR;
			case StoryMedal.NOSPECIAL:
				return !hasSpecial;
			case StoryMedal.NOUBER:
				return !hasUber;
			case StoryMedal.NOWORKER:
				return !walletUpgraded;
			case StoryMedal.TIMELIMIT:
				return frames <= slot.value;
			default:
				return false;
		}
	}
}
