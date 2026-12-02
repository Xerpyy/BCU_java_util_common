package common.pack.story;

import common.io.json.JsonClass;
import common.io.json.JsonField;

import java.util.ArrayList;


//save data stuff. stored in user/savedata/story
@JsonClass
public class StorySave {

	public static final int VERSION = 1;

	public static String key(String chapterId, String stageId) {
		return chapterId + "/" + stageId;
	}

	@JsonField
	public int version = VERSION;

	// id of pack
	@JsonField
	public String pack = "";
	// id of story
	@JsonField
	public String story = "";
	// chapter and stage the user was on last
	@JsonField
	public String lastChapter = "", lastStage = "";
	// rich cat and sniper powerup
	@JsonField
	public boolean richCat = false, sniperCat = false;
	//star difficulty stuff. chapter id + "/" + stage id + "=" + star, the star
	@JsonField(generic = String.class)
	public ArrayList<String> stars = new ArrayList<>();
	//cleared stages, as chapter id + "/" + stage id
	@JsonField(generic = String.class)
	public ArrayList<String> cleared = new ArrayList<>();

	@JsonClass.JCConstructor
	public StorySave() {
	}

	public StorySave(String pack, String story) {
		this.pack = pack;
		this.story = story;
	}

	//@return the chosen star difficulty of the stage, counted from 0
	public int getStar(String chapterId, String stageId) {
		String prefix = key(chapterId, stageId) + "=";
		for (String s : stars)
			if (s.startsWith(prefix))
				try {
					return Math.max(0, Integer.parseInt(s.substring(prefix.length())));
				} catch (NumberFormatException e) {
					return 0;
				}
		return 0;
	}

	//@param star the star difficulty counted from 0, 0 is the default and is not stored
	public void setStar(String chapterId, String stageId, int star) {
		String prefix = key(chapterId, stageId) + "=";
		stars.removeIf(s -> s.startsWith(prefix));
		if (star > 0)
			stars.add(prefix + star);
	}

	public boolean isCleared(String chapterId, String stageId) {
		return cleared.contains(key(chapterId, stageId));
	}

	//@return true if the stage was not cleared before
	public boolean setCleared(String chapterId, String stageId) {
		String k = key(chapterId, stageId);
		if (cleared.contains(k))
			return false;
		cleared.add(k);
		return true;
	}
}
