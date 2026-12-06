package common.pack.story;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;


//medal types, names are also the asset names: <type>1-4.png
public class StoryMedal {

	public static final String MAXCATS = "maxcats", MONEYLIMIT = "moneylimit", NOCANNON = "nocannon",
			NODAMAGE = "nodamage", NOPOWERUP = "nopowerup", NOR = "noR", NOSR = "noSR",
			NOSPECIAL = "noSpecial", NOUBER = "nouber", NOWORKER = "noworker", TIMELIMIT = "timelimit";

	public static final String MASTERY = "mastery", COMPLETE = "complete";

	public static final List<String> TYPES = Collections.unmodifiableList(Arrays.asList(MAXCATS, MONEYLIMIT, NOCANNON,
			NODAMAGE, NOPOWERUP, NOR, NOSR, NOSPECIAL, NOUBER, NOWORKER, TIMELIMIT));

	//variants per medal
	public static final int VARIANTS = 4;

	//@return true if the medal has an X (units, money, frames)
	public static boolean hasValue(String type) {
		return MAXCATS.equals(type) || MONEYLIMIT.equals(type) || TIMELIMIT.equals(type);
	}

	//@return a sane X to start with in the editor
	public static int defaultValue(String type) {
		switch (type) {
			case MAXCATS:
				return 10;
			case MONEYLIMIT:
				return 10000;
			case TIMELIMIT:
				return 9000;
			default:
				return 0;
		}
	}

	/**
	 * @param star      star difficulty counted from 0
	 * @param starCount how many star difficulties the stage has
	 * @return the variant 1-4 a medal earned that star gets.The highest star of a stage always gives 4
	 */
	public static int variant(int star, int starCount) {
		if (star >= starCount - 1)
			return VARIANTS;
		return Math.max(1, Math.min(VARIANTS, star + 1));
	}
}
