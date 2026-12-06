package common.pack.story;

import common.io.json.JsonClass;
import common.io.json.JsonField;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;


/**
 * Medal progress of a story. Stored by StoryMedalIO.
 * medal is stored as the highest star it was earned on, lower stars count as earned too.
 */
@JsonClass
public class StoryMedalSave {

	public static final int VERSION = 1;

	@JsonField
	public int version = VERSION;

	@JsonField
	public String pack = "";

	@JsonField
	public String story = "";

	//chapter id + "/" + stage id + "/" + medal type + "=" + star
	@JsonField(generic = String.class)
	public ArrayList<String> medals = new ArrayList<>();

	//highest star a stage was cleared on: chapter id + "/" + stage id + "=" + star
	@JsonField(generic = String.class)
	public ArrayList<String> clears = new ArrayList<>();

	//fastest win of a stage in frames, over all star difficulties: chapter id + "/" + stage id + "=" + frames
	@JsonField(generic = String.class)
	public ArrayList<String> times = new ArrayList<>();

	//one thing to draw next to a stage name
	public static class Item {
		//asset name without the variant, a medal type or StoryMedal.MASTERY
		public final String name;
		//1-4
		public final int variant;

		public Item(String name, int variant) {
			this.name = name;
			this.variant = variant;
		}

		//file name without extension
		public String file() {
			return name + variant;
		}
	}

	@JsonClass.JCConstructor
	public StoryMedalSave() {
	}

	public StoryMedalSave(String pack, String story) {
		this.pack = pack;
		this.story = story;
	}

	private static int get(List<String> list, String prefix) {
		for (String s : list)
			if (s.startsWith(prefix))
				try {
					return Integer.parseInt(s.substring(prefix.length()));
				} catch (NumberFormatException e) {
					return -1;
				}
		return -1;
	}

	//@return true if it changed something, only ever goes up
	private static boolean raise(List<String> list, String prefix, int star) {
		if (get(list, prefix) >= star)
			return false;
		list.removeIf(s -> s.startsWith(prefix));
		list.add(prefix + star);
		return true;
	}

	//@return the fastest win of the stage in frames, -1 if never won
	public int getTime(String chapterId, String stageId) {
		return get(times, StorySave.key(chapterId, stageId) + "=");
	}

	//@return true if the time is new, only ever goes down
	private boolean faster(String key, int frames) {
		int old = get(times, key + "=");
		if (frames <= 0 || (old >= 0 && old <= frames))
			return false;
		times.removeIf(s -> s.startsWith(key + "="));
		times.add(key + "=" + frames);
		return true;
	}

	//@return the highest star the medal was earned on, -1 if never
	public int getMedal(String chapterId, String stageId, String type) {
		return get(medals, StorySave.key(chapterId, stageId) + "/" + type + "=");
	}

	//@return the highest star the stage was cleared on, -1 if never
	public int getClear(String chapterId, String stageId) {
		return get(clears, StorySave.key(chapterId, stageId) + "=");
	}
	/**
	 * Call after a win.
	 * @param star  star difficulty of the battle, counted from 0
	 * @param stats what happened in the battle
	 * @return true if the save changed
	 */
	public boolean award(String chapterId, StoryStage stage, int star, StoryBattleStats stats) {
		String key = StorySave.key(chapterId, stage.id);
		boolean ans = raise(clears, key + "=", star);
		ans |= faster(key, stats.frames);
		for (StoryMedalSlot m : stage.getMedals())
			if (stats.passes(m))
				ans |= raise(medals, key + "/" + m.type + "=", star);
		return ans;
	}
	/**
	 * What to show next to a stage name. Mastery of the lower star of the two medals,
	 * plus every single medal that reached a higher star than that.
	 * @param starCount how many star difficulties the stage has
	 */
	public List<Item> display(String chapterId, StoryStage stage, int starCount) {
		List<StoryMedalSlot> slots = stage.getMedals();
		int[] stars = new int[slots.size()];
		int m = Integer.MAX_VALUE;
		for (int i = 0; i < stars.length; i++) {
			stars[i] = getMedal(chapterId, stage.id, slots.get(i).type);
			m = Math.min(m, stars[i]);
		}
		if (slots.size() < 2)
			m = -1;
		List<Item> ans = new ArrayList<>();
		if (m >= 0)
			ans.add(new Item(StoryMedal.MASTERY, StoryMedal.variant(m, starCount)));
		for (int i = 0; i < stars.length; i++)
			if (stars[i] >= 0 && stars[i] > m)
				ans.add(new Item(slots.get(i).type, StoryMedal.variant(stars[i], starCount)));
		return ans;
	}

	//stage cleared on any star, according to the medal save only
	public boolean isComplete1(String chapterId, StoryStage stage) {
		return getClear(chapterId, stage.id) >= 0;
	}

	//stage cleared on the highest star and all its medals earned on the highest star (so the mastery medal is at its highest)
	public boolean isComplete2(String chapterId, StoryStage stage, int starCount) {
		int top = Math.max(1, starCount) - 1;
		if (getClear(chapterId, stage.id) < top)
			return false;
		for (StoryMedalSlot m : stage.getMedals())
			if (getMedal(chapterId, stage.id, m.type) < top)
				return false;
		return true;
	}

	//every stage complete1. A chapter without stages is never complete here
	public boolean isChapterComplete1(StoryChapter c) {
		if (c.stages.isEmpty())
			return false;
		for (StoryStage s : c.stages)
			if (!isComplete1(c.id, s))
				return false;
		return true;
	}

	//every stage complete2
	public boolean isChapterComplete2(StoryChapter c, ToIntFunction<StoryStage> starCount) {
		if (c.stages.isEmpty())
			return false;
		for (StoryStage s : c.stages)
			if (!isComplete2(c.id, s, starCount.applyAsInt(s)))
				return false;
		return true;
	}
}
