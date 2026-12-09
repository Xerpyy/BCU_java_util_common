package common.pack.story;

import common.io.json.JsonClass;
import common.io.json.JsonField;
import common.pack.Identifier;
import common.util.stage.Stage;
import common.util.stage.StageMap;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;


// map turned into a chapter. Stage n+1 unlocks when stage n is cleared.
@JsonClass
public class StoryChapter {

	@JsonField
	public String id = "";

	@JsonField
	public String name = "";

	//position inside a story
	@JsonField
	public int order = 0;

	// the map this chapter was made from
	@JsonField
	public Identifier<StageMap> map;

	// file name for map background. empty if none
	@JsonField
	public String background = "";

	public static final int DEFAULT_COLOR = 0x1E1E1E;

	// color of the background
	@JsonField
	public int color = DEFAULT_COLOR;

	//animations on the map, drawn in this order below the stage markers
	@JsonField(generic = StoryDecoration.class)
	public ArrayList<StoryDecoration> decorations = new ArrayList<>();

	@JsonField(generic = StoryStage.class)
	public ArrayList<StoryStage> stages = new ArrayList<>();

	@JsonClass.JCConstructor
	public StoryChapter() {
	}

	public StoryChapter(String id, String name) {
		this.id = id;
		this.name = name;
	}

	public StoryStage findStage(String stageId) {
		for (StoryStage s : stages)
			if (s.id.equals(stageId))
				return s;
		return null;
	}

	//@return true if the stage belongs to the map of this chapter
	public boolean owns(Identifier<Stage> st) {
		return map != null && st != null && st.pack != null && st.pack.equals(map.pack + "/" + map.id);
	}


	//sort by order
	public void normalize() {
		stages.sort(Comparator.comparingInt(s -> s.order));
		for (int i = 0; i < stages.size(); i++)
			stages.get(i).order = i;
	}

	/**
	 * move a stage in the order
	 * @param delta -1 to move earlier, 1 to move later
	 * @return false if it cannot move
	 * this is probably messy but it works
	 */
	public boolean moveStage(StoryStage s, int delta) {
		normalize();
		int i = stages.indexOf(s);
		int j = i + delta;
		if (i < 0 || j < 0 || j >= stages.size())
			return false;
		stages.set(i, stages.get(j));
		stages.set(j, s);
		for (int k = 0; k < stages.size(); k++)
			stages.get(k).order = k;
		return true;
	}
	public String newStageId() {
		Set<String> used = new HashSet<>();
		for (StoryStage s : stages)
			used.add(s.id);
		return StoryPack.uniqueId("st", used);
	}
	@Override
	public String toString() {
		return name.isEmpty() ? id : name;
	}
}
