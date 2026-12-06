package common.pack.story;

import common.io.json.JsonClass;
import common.io.json.JsonField;
import common.pack.Identifier;
import common.util.stage.Stage;

import java.util.ArrayList;

@JsonClass
public class StoryStage {

	// you know what an ID is
	@JsonField
	public String id = "";
	//display name, if empty the name of the referenced stage is used. (currently unnused)
	@JsonField
	public String name = "";
	//text shown before the stage starts, may be empty
	@JsonField
	public String intro = "";
	//position inside the chapter, lower comes first. Independent of id
	@JsonField
	public int order = 0;
	//position on the chapter background in pixels, origin is top left cornerr. the point is the center of the stage marker
	@JsonField
	public int x = 0, y = 0;
	//stage to be played, null while not chosen in the editor
	@JsonField
	public Identifier<Stage> stage;
	//medals of this stage, max 2. If empty the default medals are used (no uber, no powerups)
	@JsonField(generic = StoryMedalSlot.class)
	public ArrayList<StoryMedalSlot> medals = new ArrayList<>();

	@JsonClass.JCConstructor
	public StoryStage() {
	}

	public StoryStage(String id, String name) {
		this.id = id;
		this.name = name;
	}

	//@return the medals that count: the assigned ones (max 2, no type twice) or nouber + nopowerup if there are none
	public ArrayList<StoryMedalSlot> getMedals() {
		ArrayList<StoryMedalSlot> ans = new ArrayList<>();
		for (StoryMedalSlot m : medals) {
			if (ans.size() >= 2)
				break;
			if (m == null || !StoryMedal.TYPES.contains(m.type))
				continue;
			boolean dup = false;
			for (StoryMedalSlot a : ans)
				dup |= a.type.equals(m.type);
			if (!dup)
				ans.add(m);
		}
		if (ans.isEmpty() && medals.isEmpty()) {
			ans.add(new StoryMedalSlot(StoryMedal.NOUBER, 0));
			ans.add(new StoryMedalSlot(StoryMedal.NOPOWERUP, 0));
		}
		return ans;
	}
	@Override
	public String toString() {
		return name.isEmpty() ? id : name;
	}
}
